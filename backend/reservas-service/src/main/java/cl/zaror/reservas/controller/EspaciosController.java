package cl.zaror.reservas.controller;

import cl.zaror.reservas.dto.DisponibilidadResponse;
import cl.zaror.reservas.dto.EspacioResponse;
import cl.zaror.reservas.dto.EstadoEspacio;
import cl.zaror.reservas.service.ReservasService;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@SecurityRequirement(name = "bearer")
@RequiredArgsConstructor
@RequestMapping("/api/espacios")
class EspaciosController {
    private final ReservasService servicio;

    @GetMapping
    List<EspacioResponse> listar() { return servicio.espacios(); }

    @GetMapping("/{id}")
    EspacioResponse consultar(@PathVariable String id) { return servicio.espacio(id); }

    @PatchMapping("/{id}/estado")
    EspacioResponse estado(@PathVariable String id, @Valid @RequestBody EstadoEspacio datos) {
        return servicio.habilitar(id, datos.habilitado());
    }

    @GetMapping("/{id}/disponibilidad")
    DisponibilidadResponse disponibilidad(@PathVariable String id, @RequestParam String fecha) {
        return servicio.disponibilidad(id, fecha);
    }
}
