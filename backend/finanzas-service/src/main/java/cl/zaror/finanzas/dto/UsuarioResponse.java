package cl.zaror.finanzas.dto;

import cl.zaror.finanzas.model.RolUsuario;

public record UsuarioResponse(String id, String nombre, String correo, RolUsuario rol, boolean activo) {}
