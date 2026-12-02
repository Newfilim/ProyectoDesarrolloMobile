package cl.zaror.reservas.model;

import org.springframework.data.mongodb.core.mapping.Field;

public record Pago(EstadoPago estado, @Field(write = Field.Write.ALWAYS) String comprobante) {}
