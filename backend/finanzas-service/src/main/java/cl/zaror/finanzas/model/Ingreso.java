package cl.zaror.finanzas.model;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("ingresos")
public record Ingreso(@Id ObjectId id, String descripcion, long monto, String fecha) {}
