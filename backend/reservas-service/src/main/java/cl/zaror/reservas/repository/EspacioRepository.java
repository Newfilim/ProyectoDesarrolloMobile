package cl.zaror.reservas.repository;

import cl.zaror.reservas.model.Espacio;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EspacioRepository extends MongoRepository<Espacio, ObjectId> {}
