package cl.zaror.finanzas.model;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("gastos")
public record Gasto(@Id ObjectId id, String descripcion, long monto, String fecha, CategoriaGasto categoria) {}
