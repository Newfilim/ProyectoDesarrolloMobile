package cl.zaror.finanzas.dto;

import cl.zaror.finanzas.model.CategoriaGasto;

public record CrearGasto(String descripcion, Long monto, String fecha, CategoriaGasto categoria) {}
