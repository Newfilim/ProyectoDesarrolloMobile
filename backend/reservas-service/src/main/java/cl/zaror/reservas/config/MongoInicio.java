package cl.zaror.reservas.config;

import cl.zaror.reservas.service.Semilla;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@Slf4j
class MongoInicio {
    @Bean
    MongoTransactionManager gestor(MongoDatabaseFactory factory) {
        return new MongoTransactionManager(factory);
    }

    @Bean
    TransactionTemplate transacciones(MongoTransactionManager gestor) {
        return new TransactionTemplate(gestor);
    }

    @Bean
    SmartInitializingSingleton inicializar(MongoTemplate mongo, TransactionTemplate tx, Environment env, Semilla semilla) {
        return () -> {
            if (mongo.getConverter() instanceof MappingMongoConverter converter) {
                converter.setTypeMapper(new DefaultMongoTypeMapper(null));
            }
            Document hello = mongo.executeCommand(new Document("hello", 1));
            if (!"rs0".equals(hello.getString("setName")) || !Boolean.TRUE.equals(hello.getBoolean("isWritablePrimary"))) {
                throw new IllegalStateException("Se requiere el primario del replica set rs0.");
            }
            var colecciones = List.of("espacios", "reservas", "bloques_reservados");
            var inventario = mongo.getCollectionNames();
            if (!colecciones.containsAll(inventario)) {
                throw new IllegalStateException("La base configurada contiene colecciones ajenas al servicio.");
            }
            boolean nueva = inventario.isEmpty();
            for (String nombre : colecciones) {
                if (!mongo.collectionExists(nombre)) mongo.createCollection(nombre);
            }
            indice(mongo, "espacios", new Index().on("nombre", Direction.ASC).unique());
            indice(mongo, "reservas", new Index().on("usuarioId", Direction.ASC));
            indice(mongo, "reservas", new Index().on("espacioId", Direction.ASC).on("inicio", Direction.ASC));
            indice(mongo, "reservas", new Index().on("estado", Direction.ASC).on("pago.estado", Direction.ASC));
            indice(mongo, "bloques_reservados", new Index().on("espacioId", Direction.ASC).on("inicio", Direction.ASC).unique());
            indice(mongo, "bloques_reservados", new Index().on("reservaId", Direction.ASC));
            boolean recuperar = env.getProperty("ZAROR_RECUPERAR_RESERVAS", Boolean.class, false);
            var existentes = mongo.getCollectionNames();
            tx.executeWithoutResult(status -> {
                boolean vacias = existentes.stream().allMatch(nombre -> mongo.count(new Query(), nombre) == 0);
                if (env.matchesProfiles("dev") && recuperar && !vacias) {
                    throw new IllegalStateException("La recuperación requiere una base completamente vacía.");
                }
                if (!env.matchesProfiles("dev")) return;
                if (!vacias) {
                    if (mongo.count(new Query(), "espacios") < 3) {
                        log.warn("La base dev tiene datos parciales. Se conservan los documentos existentes.");
                    }
                    return;
                }
                if (!nueva && !recuperar) {
                    log.info("Base dev vacía preexistente. La siembra requiere recuperación explícita.");
                    return;
                }
                semilla.cargar();
            });
        };
    }

    private static void indice(MongoTemplate mongo, String coleccion, Index indice) {
        mongo.indexOps(coleccion).createIndex(indice);
    }
}
