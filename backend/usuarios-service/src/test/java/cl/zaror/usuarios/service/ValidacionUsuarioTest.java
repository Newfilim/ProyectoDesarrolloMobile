package cl.zaror.usuarios.service;

import cl.zaror.usuarios.exception.ErrorApi;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidacionUsuarioTest {
    @Test
    void normalizaCorreoYNombre() {
        assertEquals("a@zaror.cl", UsuariosService.correo(" A@ZAROR.CL "));
        assertEquals("Usuario", UsuariosService.nombre(" Usuario "));
        assertThrows(ErrorApi.class, () -> UsuariosService.correo("sin-dominio"));
    }

    @Test
    void mideBytesDeLaContrasena() {
        assertDoesNotThrow(() -> UsuariosService.validarContrasena("á".repeat(36)));
        assertThrows(ErrorApi.class, () -> UsuariosService.validarContrasena("á".repeat(37)));
        assertThrows(ErrorApi.class, () -> UsuariosService.validarContrasena("corta"));
    }
}
