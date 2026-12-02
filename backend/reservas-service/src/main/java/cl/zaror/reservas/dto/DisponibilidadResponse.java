package cl.zaror.reservas.dto;

import java.util.List;

public record DisponibilidadResponse(String espacioId, String fechaOperativa, boolean habilitado,
        List<BloqueHorarioResponse> bloques) {}
