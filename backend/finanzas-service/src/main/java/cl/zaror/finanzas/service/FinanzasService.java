package cl.zaror.finanzas.service;

import cl.zaror.finanzas.dto.CrearGasto;
import cl.zaror.finanzas.dto.CrearIngreso;
import cl.zaror.finanzas.dto.GastoPorCategoriaResponse;
import cl.zaror.finanzas.dto.GastoResponse;
import cl.zaror.finanzas.dto.IngresoResponse;
import cl.zaror.finanzas.dto.ResumenFinancieroResponse;
import cl.zaror.finanzas.exception.ErrorApi;
import cl.zaror.finanzas.model.Gasto;
import cl.zaror.finanzas.model.Ingreso;
import cl.zaror.finanzas.repository.GastoRepository;
import cl.zaror.finanzas.repository.IngresoRepository;
import cl.zaror.finanzas.repository.TotalesRepository;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinanzasService {
    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final Sort ORDEN = Sort.by(Sort.Order.desc("fecha"), Sort.Order.asc("id"));
    private final IngresoRepository ingresos;
    private final GastoRepository gastos;
    private final TotalesRepository totales;
    private final Clock reloj;

    public List<IngresoResponse> ingresos() { return ingresos.findAll(ORDEN).stream().map(FinanzasService::vista).toList(); }
    public List<GastoResponse> gastos() { return gastos.findAll(ORDEN).stream().map(FinanzasService::vista).toList(); }

    public IngresoResponse crear(CrearIngreso datos) {
        return vista(ingresos.insert(new Ingreso(new ObjectId(), descripcion(datos.descripcion(), 1),
                monto(datos.monto()), fecha(datos.fecha()))));
    }

    public GastoResponse crear(CrearGasto datos) {
        if (datos.categoria() == null) throw ErrorApi.datos();
        return vista(gastos.insert(new Gasto(new ObjectId(), descripcion(datos.descripcion(), 5),
                monto(datos.monto()), fecha(datos.fecha()), datos.categoria())));
    }

    public ResumenFinancieroResponse resumen() {
        var total = totales.resumen();
        return new ResumenFinancieroResponse(total.ingresos(), total.gastos(), Math.subtractExact(total.ingresos(), total.gastos()));
    }

    public List<GastoPorCategoriaResponse> porCategoria() {
        return totales.porCategoria().entrySet().stream()
                .map(e -> new GastoPorCategoriaResponse(e.getKey(), e.getValue())).toList();
    }

    static String descripcion(String valor, int minimo) {
        if (valor == null) throw ErrorApi.datos();
        String limpio = valor.trim();
        if (limpio.isBlank() || limpio.length() < minimo || limpio.length() > 250) throw ErrorApi.datos();
        return limpio;
    }

    static long monto(Long valor) {
        if (valor == null || valor <= 0) throw ErrorApi.datos();
        return valor;
    }

    String fecha(String valor) {
        if (valor == null || !valor.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw ErrorApi.datos();
        try {
            if (LocalDate.parse(valor).isAfter(LocalDate.now(reloj.withZone(ZONA)))) throw ErrorApi.datos();
            return valor;
        } catch (DateTimeParseException ex) {
            throw ErrorApi.datos();
        }
    }

    private static IngresoResponse vista(Ingreso i) {
        return new IngresoResponse(i.id().toHexString(), i.descripcion(), i.monto(), i.fecha());
    }

    private static GastoResponse vista(Gasto g) {
        return new GastoResponse(g.id().toHexString(), g.descripcion(), g.monto(), g.fecha(), g.categoria());
    }
}
