package cl.zaror.usuarios.controller;

import cl.zaror.usuarios.dto.Consulta;
import cl.zaror.usuarios.dto.Credenciales;
import cl.zaror.usuarios.dto.UsuarioResponse;
import cl.zaror.usuarios.service.UsuariosService;
import java.util.List;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/internal/usuarios")
@RequiredArgsConstructor
class InternoController {
    private final UsuariosService servicio;

    @GetMapping("/{id}")
    UsuarioResponse identidad(@PathVariable String id) { return servicio.identidad(id); }

    @PostMapping("/validar-credenciales")
    UsuarioResponse validar(@RequestBody Credenciales datos) {
        return servicio.validar(datos.correo(), datos.contrasena());
    }

    @PostMapping("/consultar-por-ids")
    List<UsuarioResponse> porIds(@Valid @RequestBody Consulta datos) { return servicio.porIds(datos.ids()); }
}
