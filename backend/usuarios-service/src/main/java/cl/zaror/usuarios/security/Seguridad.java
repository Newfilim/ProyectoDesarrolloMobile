package cl.zaror.usuarios.security;

import cl.zaror.usuarios.dto.UsuarioResponse;
import cl.zaror.usuarios.exception.ErrorApi;
import cl.zaror.usuarios.service.UsuariosService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.type.LogicalType;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;

@Configuration
public class Seguridad {
    static final String EMISOR = "zaror-backend";
    static final String AUDIENCIA = "zaror-android";

    @Bean
    JsonMapperBuilderCustomizer tiposJsonEstrictos() {
        return builder -> builder.withCoercionConfig(LogicalType.Textual, opciones -> opciones
                .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail));
    }

    @Bean
    Clock reloj() { return Clock.systemUTC(); }

    @Bean
    SecretKeySpec clave(@Value("${JWT_SECRET}") String valor) {
        byte[] bytes = valor.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) throw new IllegalStateException("JWT_SECRET requiere 32 bytes como mínimo.");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtDecoder decoder(SecretKeySpec clave, Clock reloj) {
        var decoder = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(jwt -> {
            if (EMISOR.equals(jwt.getClaimAsString("iss")) && jwt.getAudience() != null
                    && jwt.getAudience().contains(AUDIENCIA) && jwt.getExpiresAt() != null
                    && jwt.getExpiresAt().isAfter(reloj.instant())
                    && jwt.getSubject() != null && jwt.getSubject().matches("[0-9a-f]{24}")) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        });
        return decoder;
    }

    @Bean
    SecurityFilterChain cadena(HttpSecurity http, JwtDecoder decoder, UsuariosService usuarios,
            ObjectMapper mapper, Environment env, @Value("${INTERNAL_SERVICE_SECRET}") String secreto) throws Exception {
        if (secreto.length() < 32) throw new IllegalStateException("INTERNAL_SERVICE_SECRET requiere 32 caracteres.");
        var filtro = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                    throws IOException, ServletException {
                String ruta = req.getServletPath();
                if (ruta.startsWith("/internal/")) {
                    String valor = req.getHeader("X-Internal-Service-Secret");
                    if (valor == null || !MessageDigest.isEqual(secreto.getBytes(StandardCharsets.UTF_8),
                            valor.getBytes(StandardCharsets.UTF_8))) {
                        escribir(mapper, res, ErrorApi.sesion());
                        return;
                    }
                }
                if (ruta.startsWith("/api/")) {
                    try {
                        String valor = req.getHeader("Authorization");
                        if (valor == null || !valor.startsWith("Bearer ")) throw ErrorApi.sesion();
                        UsuarioResponse usuario = usuarios.identidad(decoder.decode(valor.substring(7)).getSubject());
                        if (!usuario.activo()) throw ErrorApi.sesion();
                        var rol = new SimpleGrantedAuthority("ROLE_" + usuario.rol().name());
                        SecurityContextHolder.getContext().setAuthentication(
                                UsernamePasswordAuthenticationToken.authenticated(usuario, null, List.of(rol)));
                    } catch (JwtException | IllegalArgumentException ex) {
                        escribir(mapper, res, ErrorApi.sesion());
                        return;
                    } catch (ErrorApi ex) {
                        escribir(mapper, res, ex.estado == HttpStatus.NOT_FOUND ? ErrorApi.sesion() : ex);
                        return;
                    } catch (RuntimeException ex) {
                        escribir(mapper, res, ErrorApi.interno());
                        return;
                    }
                }
                chain.doFilter(req, res);
            }
        };
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> escribir(mapper, res, ErrorApi.sesion()))
                        .accessDeniedHandler((req, res, ex) -> escribir(mapper, res, prohibido())))
                .authorizeHttpRequests(r -> {
                    if (env.matchesProfiles("dev")) r.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs", "/v3/api-docs/**").permitAll();
                    r.requestMatchers("/internal/usuarios/**").permitAll();
                    r.requestMatchers(HttpMethod.GET, "/api/usuarios", "/api/usuarios/*").hasRole("ADMINISTRADOR");
                    r.requestMatchers(HttpMethod.POST, "/api/usuarios").hasRole("ADMINISTRADOR");
                    r.requestMatchers(HttpMethod.PUT, "/api/usuarios/*").hasRole("ADMINISTRADOR");
                    r.requestMatchers(HttpMethod.PATCH, "/api/usuarios/*/estado").hasRole("ADMINISTRADOR");
                    r.anyRequest().denyAll();
                })
                .addFilterBefore(filtro, AnonymousAuthenticationFilter.class).build();
    }

    public static ErrorApi prohibido() {
        return new ErrorApi(HttpStatus.FORBIDDEN, "ROL_NO_PERMITIDO", "El rol no tiene permiso para esta operación.");
    }

    private static void escribir(ObjectMapper mapper, HttpServletResponse res, ErrorApi error) throws IOException {
        res.setStatus(error.estado.value());
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getWriter(), error.cuerpo());
    }
}
