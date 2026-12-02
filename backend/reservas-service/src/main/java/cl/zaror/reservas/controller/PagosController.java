package cl.zaror.reservas.controller;

import cl.zaror.reservas.dto.PagoResponse;
import cl.zaror.reservas.dto.ReservaResponse;
import cl.zaror.reservas.dto.UsuarioResponse;
import cl.zaror.reservas.model.EstadoPago;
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
@RequestMapping("/api/pagos")
class PagosController {
    private final ReservasService servicio;

    @GetMapping
    List<PagoResponse> listar(@AuthenticationPrincipal UsuarioResponse actor) { return servicio.pagos(actor); }

    @PostMapping(value = "/{reservaId}/comprobante", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ReservaResponse subir(@PathVariable String reservaId, @RequestPart("archivo") MultipartFile archivo,
            @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.subir(reservaId, actor, archivo);
    }

    @GetMapping(value = "/{reservaId}/comprobante", produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE})
    ResponseEntity<byte[]> descargar(@PathVariable String reservaId, @AuthenticationPrincipal UsuarioResponse actor) {
        var descarga = servicio.descargar(reservaId, actor);
        return ResponseEntity.ok().contentType(descarga.tipo()).cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff").body(descarga.contenido());
    }

    @PatchMapping("/{reservaId}/confirmar")
    PagoResponse confirmar(@PathVariable String reservaId, @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.revisar(reservaId, actor, EstadoPago.CONFIRMADO);
    }

    @PatchMapping("/{reservaId}/rechazar")
    PagoResponse rechazar(@PathVariable String reservaId, @AuthenticationPrincipal UsuarioResponse actor) {
        return servicio.revisar(reservaId, actor, EstadoPago.RECHAZADO);
    }
}
