package cl.zaror.reservas.repository;

import cl.zaror.reservas.model.Bloque;
import cl.zaror.reservas.model.BloqueReservado;
import cl.zaror.reservas.model.EstadoReserva;
import cl.zaror.reservas.model.Pago;
import cl.zaror.reservas.model.Reserva;
import cl.zaror.reservas.service.ReservasService;
import java.time.Instant;
import java.util.*;
import java.util.function.Supplier;
import java.util.concurrent.locks.ReentrantLock;

import com.mongodb.MongoException;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.*;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@RequiredArgsConstructor
public class EscrituraReservas {
    private final MongoTemplate mongo;
    private final TransactionTemplate tx;
    private final ReentrantLock lock = new ReentrantLock();

    public <T> T serializar(Supplier<T> operacion) {
        lock.lock();
        try { return operacion.get(); }
        finally { lock.unlock(); }
    }

    public <T> T transaccion(Supplier<T> operacion) {
        for (int intento = 1; ; intento++) {
            try {
                return tx.execute(status -> operacion.get());
            } catch (RuntimeException ex) {
                if (intento >= 3 || etiqueta(ex, "UnknownTransactionCommitResult")
                        || !etiqueta(ex, "TransientTransactionError")) throw ex;
            }
        }
    }

    private static boolean etiqueta(Throwable ex, String etiqueta) {
        for (Throwable causa = ex; causa != null; causa = causa.getCause()) {
            if (causa instanceof MongoException mongo && mongo.hasErrorLabel(etiqueta)) return true;
        }
        return false;
    }

    public void bloquear(Reserva reserva, List<Bloque> bloques) {
        var documentos = bloques.stream().map(b -> new BloqueReservado(new ObjectId(), reserva.id(),
                reserva.espacioId(), b.inicio())).toList();
        mongo.insert(documentos, BloqueReservado.class);
    }

    public Set<Instant> ocupados(ObjectId espacioId, List<Instant> inicios) {
        var filtro = Query.query(Criteria.where("espacioId").is(espacioId).and("inicio").in(inicios));
        Set<Instant> resultado = new HashSet<>();
        for (BloqueReservado bloque : mongo.find(filtro, BloqueReservado.class)) resultado.add(bloque.inicio());
        return resultado;
    }

    public Reserva cambiar(Reserva anterior, EstadoReserva estado, Pago pago) {
        Criteria filtro = Criteria.where("_id").is(anterior.id()).and("estado").is(anterior.estado());
        if (anterior.pago() == null) filtro.and("pago").is(null);
        else filtro.and("pago.estado").is(anterior.pago().estado()).and("pago.comprobante").is(anterior.pago().comprobante());
        var cambios = new Update().set("estado", estado).set("pago", pago);
        Reserva resultado = mongo.findAndModify(Query.query(filtro), cambios,
                FindAndModifyOptions.options().returnNew(true), Reserva.class);
        if (resultado == null) throw ReservasService.transicion();
        return resultado;
    }

    public void liberar(ObjectId reservaId) {
        mongo.remove(Query.query(Criteria.where("reservaId").is(reservaId)), BloqueReservado.class);
    }
}
