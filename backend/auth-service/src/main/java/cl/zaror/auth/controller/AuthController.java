package cl.zaror.auth.controller;

import cl.zaror.auth.dto.LoginRequest;
import cl.zaror.auth.dto.LoginResponse;
import cl.zaror.auth.dto.UsuarioResponse;
import cl.zaror.auth.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {

    private final AuthService servicio;

    @PostMapping("/login")
    LoginResponse login(@Valid @RequestBody LoginRequest datos) { return servicio.login(datos); }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearer")
    UsuarioResponse me(@AuthenticationPrincipal UsuarioResponse usuario) { return usuario; }
}
