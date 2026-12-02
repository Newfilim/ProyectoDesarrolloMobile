package cl.zaror.reservas.service;

import cl.zaror.reservas.client.UsuariosClient;
import cl.zaror.reservas.dto.BloqueHorarioResponse;
import cl.zaror.reservas.dto.Descarga;
import cl.zaror.reservas.dto.DisponibilidadResponse;
import cl.zaror.reservas.dto.EspacioResponse;
import cl.zaror.reservas.dto.PagoReserva;
import cl.zaror.reservas.dto.PagoResponse;
import cl.zaror.reservas.dto.ReservaResponse;
import cl.zaror.reservas.dto.Solicitud;
import cl.zaror.reservas.dto.UsuarioResponse;
import cl.zaror.reservas.exception.ErrorApi;
import cl.zaror.reservas.model.Bloque;
import cl.zaror.reservas.model.Espacio;
import cl.zaror.reservas.model.EstadoPago;
import cl.zaror.reservas.model.EstadoReserva;
import cl.zaror.reservas.model.Pago;
import cl.zaror.reservas.model.Reserva;
import cl.zaror.reservas.model.RolUsuario;
import cl.zaror.reservas.repository.EscrituraReservas;
import cl.zaror.reservas.repository.EspacioRepository;
import cl.zaror.reservas.repository.ReservaRepository;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.mongodb.MongoException;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservasService {
    private static final Sort ORDEN = Sort.by(Sort.Order.desc("inicio"), Sort.Order.asc("id"));
    private final EspacioRepository espacios;
    private final ReservaRepository reservas;
    private final EscrituraReservas escritura;
    private final Calendario calendario;
    private final UsuariosClient usuarios;
    private final Comprobantes archivos;

    public List<EspacioResponse> espacios() {
        return espacios.findAll(Sort.by("nombre", "id")).stream().map(ReservasService::vista).toList();
    }

    public EspacioResponse espacio(String id) { return vista(buscarEspacio(id(id))); }

    public EspacioResponse habilitar(String id, boolean habilitado) {
        return escritura.serializar(() -> {
            Espacio anterior = buscarEspacio(id(id));
            if (anterior.habilitado() == habilitado) return vista(anterior);
            return vista(espacios.save(new Espacio(anterior.id(), anterior.nombre(), anterior.capacidadMaxima(), habilitado)));
        });
    }

    public DisponibilidadResponse disponibilidad(String id, String fechaOperativa) {
        Espacio espacio = buscarEspacio(id(id));
        var fecha = Calendario.fecha(fechaOperativa);
        var bloques = calendario.bloques(fecha);
        Set<Instant> ocupados = escritura.ocupados(espacio.id(), bloques.stream().map(Bloque::inicio).toList());
        return new DisponibilidadResponse(espacio.id().toHexString(), fechaOperativa, espacio.habilitado(), bloques.stream()
                .map(b -> new BloqueHorarioResponse(b.inicio(), b.fin(), espacio.habilitado()
                        && calendario.esFuturo(fecha, b.inicio()) && !ocupados.contains(b.inicio()))).toList());
    }

    public ReservaResponse crear(Solicitud datos, UsuarioResponse actor) {
        ObjectId espacioId = id(datos.espacioId());
        var fecha = Calendario.fecha(datos.fechaOperativa());
        Instant inicio = Calendario.instante(datos.inicio());
        Instant fin = Calendario.instante(datos.fin());
        var nueva = new Reserva(new ObjectId(), id(actor.id()), espacioId, fecha.toString(), inicio, fin,
                EstadoReserva.PENDIENTE, null);
        try {
            return escritura.serializar(() -> escritura.transaccion(() -> {
                var bloques = calendario.rango(fecha, inicio, fin);
                Espacio espacio = buscarEspacio(espacioId);
                if (!espacio.habilitado()) throw ErrorApi.conflicto("ESPACIO_DESHABILITADO", "El espacio está deshabilitado.");
                reservas.insert(nueva);
                escritura.bloquear(nueva, bloques);
                return vista(nueva, actor, espacio, actor);
            }));
        } catch (DuplicateKeyException ex) {
            throw ErrorApi.conflicto("HORARIO_OCUPADO", "Uno o más horarios seleccionados ya no están disponibles.");
        }
    }

    public ReservaResponse detalle(String id, UsuarioResponse actor) {
        Reserva reserva = buscar(id);
        propio(reserva, actor);
        return responder(reserva, actor);
    }

    public List<ReservaResponse> listado(UsuarioResponse actor, boolean propio) {
        List<Reserva> resultado = propio ? reservas.findByUsuarioId(id(actor.id()), ORDEN) : reservas.findAll(ORDEN);
        return enriquecer(resultado, actor);
    }

    public ReservaResponse decidir(String id, UsuarioResponse actor, boolean aprobar, boolean impago) {
        Reserva resultado = escritura.serializar(() -> escritura.transaccion(() -> {
            Reserva anterior = buscar(id);
            Pago pago = anterior.pago();
            if (impago) {
                if (anterior.estado() != EstadoReserva.APROBADA) throw transicion();
                if (pago == null) throw ErrorApi.interno();
                if (pago.estado() != EstadoPago.PENDIENTE && pago.estado() != EstadoPago.RECHAZADO) throw transicion();
                pago = new Pago(EstadoPago.RECHAZADO, pago.comprobante());
            } else {
                if (anterior.estado() != EstadoReserva.PENDIENTE) throw transicion();
                pago = aprobar ? new Pago(EstadoPago.PENDIENTE, null) : null;
            }
            Reserva cambiada = escritura.cambiar(anterior, aprobar ? EstadoReserva.APROBADA : EstadoReserva.RECHAZADA, pago);
            if (!aprobar) escritura.liberar(anterior.id());
            return cambiada;
        }));
        return responder(resultado, actor);
    }

    public List<PagoResponse> pagos(UsuarioResponse actor) {
        var resultado = reservas.conComprobante(ORDEN).stream().filter(r -> archivos.existe(r.pago().comprobante())).toList();
        return enriquecer(resultado, actor).stream().map(ReservasService::vistaPago).toList();
    }

    public ReservaResponse subir(String id, UsuarioResponse actor, MultipartFile archivo) {
        Reserva resultado = escritura.serializar(() -> {
            Reserva anterior = buscar(id);
            propio(anterior, actor);
            if (anterior.estado() != EstadoReserva.APROBADA) throw transicion();
            Pago pago = pago(anterior);
            if (pago.estado() != EstadoPago.PENDIENTE && pago.estado() != EstadoPago.RECHAZADO) throw transicion();
            String nuevo = archivos.escribir(archivo);
            Reserva cambiada;
            try {
                cambiada = escritura.cambiar(anterior, EstadoReserva.APROBADA, new Pago(EstadoPago.EN_REVISION, nuevo));
            } catch (RuntimeException ex) {
                verificarLimpieza(anterior.id(), nuevo, ex);
                throw ex;
            }
            archivos.limpiar(pago.comprobante());
            return cambiada;
        });
        return responder(resultado, actor);
    }

    private void verificarLimpieza(ObjectId reservaId, String nuevo, RuntimeException fallo) {
        Reserva actual;
        try {
            actual = reservas.findById(reservaId).orElse(null);
        } catch (RuntimeException ex) {
            log.warn("Se conservó un comprobante porque su referencia no pudo comprobarse.");
            return;
        }
        if (actual != null && actual.pago() != null && nuevo.equals(actual.pago().comprobante())) return;
        if (rechazoDefinitivo(fallo)) {
            archivos.limpiar(nuevo);
        } else {
            log.warn("Se conservó un comprobante porque el resultado de la escritura es incierto.");
        }
    }

    private static boolean rechazoDefinitivo(RuntimeException fallo) {
        if (fallo instanceof ErrorApi || fallo instanceof DuplicateKeyException) return true;
        for (Throwable causa = fallo; causa != null; causa = causa.getCause()) {
            // MongoDB confirma que la validación del documento rechazó la escritura.
            if (causa instanceof MongoException mongo && mongo.getCode() == 121) return true;
        }
        return false;
    }

    public Descarga descargar(String id, UsuarioResponse actor) {
        return escritura.serializar(() -> {
            Reserva reserva = buscar(id);
            propio(reserva, actor);
            String nombre = reserva.pago() == null ? null : reserva.pago().comprobante();
            byte[] contenido = archivos.leer(nombre);
            return new Descarga(nombre.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG, contenido);
        });
    }

    public PagoResponse revisar(String id, UsuarioResponse actor, EstadoPago estado) {
        Reserva resultado = escritura.serializar(() -> {
            Reserva anterior = buscar(id);
            if (anterior.estado() != EstadoReserva.APROBADA) throw transicion();
            Pago pago = pago(anterior);
            if (pago.estado() != EstadoPago.EN_REVISION) throw transicion();
            if (!archivos.existe(pago.comprobante())) throw ErrorApi.ausente();
            return escritura.cambiar(anterior, EstadoReserva.APROBADA, new Pago(estado, pago.comprobante()));
        });
        return vistaPago(responder(resultado, actor));
    }

    private List<ReservaResponse> enriquecer(List<Reserva> datos, UsuarioResponse actor) {
        var ids = datos.stream().map(r -> r.usuarioId().toHexString()).distinct().toList();
        Map<String, UsuarioResponse> identidades = usuarios.porIds(ids).stream()
                .collect(Collectors.toMap(UsuarioResponse::id, Function.identity()));
        var idsEspacios = datos.stream().map(Reserva::espacioId).distinct().toList();
        Map<ObjectId, Espacio> porEspacio = new HashMap<>();
        for (Espacio espacio : espacios.findAllById(idsEspacios)) porEspacio.put(espacio.id(), espacio);
        return datos.stream().map(r -> vista(r, identidades.get(r.usuarioId().toHexString()),
                porEspacio.get(r.espacioId()), actor)).toList();
    }

    private ReservaResponse responder(Reserva reserva, UsuarioResponse actor) {
        UsuarioResponse usuario = reserva.usuarioId().toHexString().equals(actor.id()) ? actor
                : usuarios.porIds(List.of(reserva.usuarioId().toHexString())).stream().findFirst().orElseThrow(ErrorApi::interno);
        return vista(reserva, usuario, buscarEspacio(reserva.espacioId()), actor);
    }

    private ReservaResponse vista(Reserva reserva, UsuarioResponse usuario, Espacio espacio, UsuarioResponse actor) {
        if (usuario == null || espacio == null) throw ErrorApi.interno();
        String url = null;
        if (reserva.pago() != null && archivos.existe(reserva.pago().comprobante())
                && (actor.rol() == RolUsuario.TESORERIA || actor.id().equals(usuario.id()) && actor.rol() == RolUsuario.RESIDENTE)) {
            url = "/api/pagos/" + reserva.id().toHexString() + "/comprobante";
        }
        PagoReserva pago = reserva.pago() == null ? null : new PagoReserva(reserva.pago().estado(), url);
        return new ReservaResponse(reserva.id().toHexString(), usuario.id(), usuario.nombre(), espacio.id().toHexString(),
                espacio.nombre(), reserva.fechaOperativa(), reserva.inicio(), reserva.fin(), reserva.estado(), pago);
    }

    private static PagoResponse vistaPago(ReservaResponse reserva) {
        return new PagoResponse(reserva.id(), reserva.usuarioId(), reserva.nombreUsuario(), reserva.espacioId(),
                reserva.nombreEspacio(), reserva.fechaOperativa(), reserva.inicio(), reserva.fin(),
                reserva.estado(), reserva.pago().estado(), reserva.pago().comprobanteUrl());
    }

    private static EspacioResponse vista(Espacio espacio) {
        return new EspacioResponse(espacio.id().toHexString(), espacio.nombre(), espacio.capacidadMaxima(), espacio.habilitado());
    }

    private static void propio(Reserva reserva, UsuarioResponse actor) {
        if (actor.rol() == RolUsuario.RESIDENTE && !reserva.usuarioId().toHexString().equals(actor.id())) throw ErrorApi.ausente();
    }

    private Espacio buscarEspacio(ObjectId id) { return espacios.findById(id).orElseThrow(ErrorApi::ausente); }
    private Reserva buscar(String valor) { return reservas.findById(id(valor)).orElseThrow(ErrorApi::ausente); }

    private static ObjectId id(String valor) {
        if (valor == null || !ObjectId.isValid(valor)) throw ErrorApi.datos();
        return new ObjectId(valor);
    }

    private static Pago pago(Reserva reserva) {
        if (reserva.pago() == null) throw ErrorApi.interno();
        return reserva.pago();
    }

    public static ErrorApi transicion() {
        return ErrorApi.conflicto("TRANSICION_INVALIDA", "La operación no es válida para el estado actual.");
    }
}
