package cl.zaror.usuarios.dto;

import jakarta.validation.constraints.NotNull;

public record Estado(@NotNull Boolean activo) {}
