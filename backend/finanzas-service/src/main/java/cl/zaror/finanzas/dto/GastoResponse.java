package cl.zaror.finanzas.dto;

import cl.zaror.finanzas.model.CategoriaGasto;

public record GastoResponse(String id, String descripcion, long monto, String fecha, CategoriaGasto categoria) {}
