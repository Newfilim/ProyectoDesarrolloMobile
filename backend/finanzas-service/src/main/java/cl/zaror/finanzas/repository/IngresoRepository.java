package cl.zaror.finanzas.repository;

import cl.zaror.finanzas.model.Ingreso;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IngresoRepository extends MongoRepository<Ingreso, ObjectId> {}
