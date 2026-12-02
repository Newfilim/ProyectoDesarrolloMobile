package cl.zaror.auth.dto;

import cl.zaror.auth.model.RolUsuario;

public record UsuarioResponse(String id, String nombre, String correo, RolUsuario rol, boolean activo) {}
