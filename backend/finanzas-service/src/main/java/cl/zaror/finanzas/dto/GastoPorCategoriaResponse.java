package cl.zaror.finanzas.dto;

import cl.zaror.finanzas.model.CategoriaGasto;

public record GastoPorCategoriaResponse(CategoriaGasto categoria, long total) {}
