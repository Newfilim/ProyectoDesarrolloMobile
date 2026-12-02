package cl.zaror.usuarios.controller;

import cl.zaror.usuarios.dto.Crear;
import cl.zaror.usuarios.dto.Editar;
import cl.zaror.usuarios.dto.Estado;
import cl.zaror.usuarios.dto.UsuarioResponse;
import cl.zaror.usuarios.service.UsuariosService;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@SecurityRequirement(name = "bearer")
@RequiredArgsConstructor
class UsuariosController {
    private final UsuariosService servicio;

    @GetMapping
    List<UsuarioResponse> todos() { return servicio.todos(); }

    @GetMapping("/{id}")
    UsuarioResponse uno(@PathVariable String id) { return servicio.identidad(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    UsuarioResponse crear(@RequestBody Crear datos) {
        return servicio.crear(datos.nombre(), datos.correo(), datos.contrasena(), datos.rol());
    }

    @PutMapping("/{id}")
    UsuarioResponse editar(@PathVariable String id, @RequestBody Editar datos) {
        return servicio.editar(id, datos.nombre(), datos.correo());
    }

    @PatchMapping("/{id}/estado")
    UsuarioResponse estado(@PathVariable String id, @Valid @RequestBody Estado datos) {
        return servicio.estado(id, datos.activo());
    }
}
