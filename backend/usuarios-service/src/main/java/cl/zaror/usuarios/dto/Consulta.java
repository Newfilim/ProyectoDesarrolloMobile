package cl.zaror.usuarios.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record Consulta(@NotNull List<@NotNull String> ids) {}
