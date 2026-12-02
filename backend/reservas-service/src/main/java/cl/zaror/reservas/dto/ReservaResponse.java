package cl.zaror.reservas.dto;

import cl.zaror.reservas.model.EstadoReserva;
import java.time.Instant;

public record ReservaResponse(String id, String usuarioId, String nombreUsuario, String espacioId, String nombreEspacio,
        String fechaOperativa, Instant inicio, Instant fin, EstadoReserva estado, PagoReserva pago) {}
