package cl.zaror.reservas.model;

import java.time.Instant;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("bloques_reservados")
public record BloqueReservado(@Id ObjectId id, ObjectId reservaId, ObjectId espacioId, Instant inicio) {}
