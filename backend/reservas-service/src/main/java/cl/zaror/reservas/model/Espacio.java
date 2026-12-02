package cl.zaror.reservas.model;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("espacios")
public record Espacio(@Id ObjectId id, String nombre, int capacidadMaxima, boolean habilitado) {}
