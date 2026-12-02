package cl.zaror.reservas.dto;

import java.time.Instant;

public record BloqueHorarioResponse(Instant inicio, Instant fin, boolean disponible) {}
