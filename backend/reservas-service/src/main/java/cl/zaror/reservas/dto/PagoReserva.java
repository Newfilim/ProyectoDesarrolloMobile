package cl.zaror.reservas.dto;

import cl.zaror.reservas.model.EstadoPago;

public record PagoReserva(EstadoPago estado, String comprobanteUrl) {}
