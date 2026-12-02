package cl.zaror.usuarios.dto;

import cl.zaror.usuarios.model.RolUsuario;

public record UsuarioResponse(String id, String nombre, String correo, RolUsuario rol, boolean activo) {}
