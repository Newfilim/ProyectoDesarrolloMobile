package cl.zaror.auth.service;

import cl.zaror.auth.client.UsuariosClient;
import cl.zaror.auth.dto.LoginRequest;
import cl.zaror.auth.dto.LoginResponse;
import cl.zaror.auth.security.Seguridad;
import java.time.Clock;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final int TTL = 28800;
    private final UsuariosClient usuarios;
    private final JwtEncoder encoder;
    private final Clock reloj;

    AuthService(UsuariosClient usuarios, SecretKeySpec clave, Clock reloj) {
        this.usuarios = usuarios;
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(clave));
        this.reloj = reloj;
    }

    public LoginResponse login(LoginRequest datos) {
        var usuario = usuarios.validar(datos);
        var ahora = reloj.instant();
        var claims = JwtClaimsSet.builder().subject(usuario.id()).issuer(Seguridad.EMISOR)
                .audience(List.of(Seguridad.AUDIENCIA)).issuedAt(ahora).expiresAt(ahora.plusSeconds(TTL)).build();
        var jwt = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims));
        return new LoginResponse(jwt.getTokenValue(), "Bearer", TTL, usuario);
    }
}
