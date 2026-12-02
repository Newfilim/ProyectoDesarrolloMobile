package cl.zaror.finanzas.repository;

import cl.zaror.finanzas.model.Gasto;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface GastoRepository extends MongoRepository<Gasto, ObjectId> {}
