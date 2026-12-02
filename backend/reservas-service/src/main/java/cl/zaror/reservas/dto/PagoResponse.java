package cl.zaror.reservas.dto;

import cl.zaror.reservas.model.EstadoPago;
import cl.zaror.reservas.model.EstadoReserva;
import java.time.Instant;

public record PagoResponse(String reservaId, String usuarioId, String nombreUsuario, String espacioId, String nombreEspacio,
        String fechaOperativa, Instant inicio, Instant fin, EstadoReserva estadoReserva,
        EstadoPago estadoPago, String comprobanteUrl) {}
