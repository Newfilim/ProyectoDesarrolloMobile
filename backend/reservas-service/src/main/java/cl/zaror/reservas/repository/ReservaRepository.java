package cl.zaror.reservas.repository;

import cl.zaror.reservas.model.Reserva;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface ReservaRepository extends MongoRepository<Reserva, ObjectId> {
    List<Reserva> findByUsuarioId(ObjectId usuarioId, Sort orden);

    @Query("{'pago.comprobante': {$exists: true, $ne: null}}")
    List<Reserva> conComprobante(Sort orden);
}
