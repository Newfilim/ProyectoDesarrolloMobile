package cl.zaror.reservas.model;

import java.time.Instant;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document("reservas")
public record Reserva(@Id ObjectId id, ObjectId usuarioId, ObjectId espacioId, String fechaOperativa,
        Instant inicio, Instant fin, EstadoReserva estado, @Field(write = Field.Write.ALWAYS) Pago pago) {}
