package cl.zaror.reservas.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoEspacio(@NotNull Boolean habilitado) {}
