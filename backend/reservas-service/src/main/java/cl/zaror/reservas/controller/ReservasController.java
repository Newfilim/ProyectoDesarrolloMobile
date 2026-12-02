package cl.zaror.reservas.controller;

import cl.zaror.reservas.dto.ReservaResponse;
import cl.zaror.reservas.dto.Solicitud;
import cl.zaror.reservas.dto.UsuarioResponse;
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
@RequestMapping("/api/reservas")
class ReservasController {
    private final ReservasService servicio;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ReservaResponse crear(@RequestBody Solicitud datos, @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.crear(datos, actor);
    }

    @GetMapping("/mis-reservas")
    List<ReservaResponse> propias(@AuthenticationPrincipal UsuarioResponse actor) { return servicio.listado(actor, true); }

    @GetMapping
    List<ReservaResponse> todas(@AuthenticationPrincipal UsuarioResponse actor) { return servicio.listado(actor, false); }

    @GetMapping("/{id}")
    ReservaResponse detalle(@PathVariable String id, @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.detalle(id, actor);
    }

    @PatchMapping("/{id}/aprobar")
    ReservaResponse aprobar(@PathVariable String id, @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.decidir(id, actor, true, false);
    }

    @PatchMapping("/{id}/rechazar")
    ReservaResponse rechazar(@PathVariable String id, @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.decidir(id, actor, false, false);
    }

    @PatchMapping("/{id}/rechazar-impago")
    ReservaResponse impago(@PathVariable String id, @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.decidir(id, actor, false, true);
    }
}
