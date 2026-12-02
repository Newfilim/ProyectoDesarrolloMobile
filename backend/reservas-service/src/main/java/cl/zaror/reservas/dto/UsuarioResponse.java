package cl.zaror.reservas.dto;

import cl.zaror.reservas.model.RolUsuario;

public record UsuarioResponse(String id, String nombre, String correo, RolUsuario rol, boolean activo) {}
