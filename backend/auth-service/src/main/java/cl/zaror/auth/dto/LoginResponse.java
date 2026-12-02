package cl.zaror.auth.dto;

public record LoginResponse(String token, String tipoToken, int expiraEn, UsuarioResponse usuario) {}
