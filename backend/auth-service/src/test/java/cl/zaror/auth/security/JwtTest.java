package cl.zaror.auth.security;

import java.time.*;
import java.util.List;
import java.security.SecureRandom;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import static org.junit.jupiter.api.Assertions.*;

class JwtTest {
    private final Instant ahora = Instant.parse("2026-12-01T12:00:00Z");
    private final SecretKeySpec clave = clave();
    private final JwtDecoder decoder = new Seguridad().decoder(clave, Clock.fixed(ahora, ZoneOffset.UTC));

    @Test
    void validaFirmaYReclamos() {
        assertEquals("0123456789abcdef01234567", decoder.decode(token(clave, Seguridad.EMISOR, Seguridad.AUDIENCIA, 1)).getSubject());
        assertThrows(JwtException.class, () -> decoder.decode(token(clave(), Seguridad.EMISOR, Seguridad.AUDIENCIA, 1)));
        assertThrows(JwtException.class, () -> decoder.decode(token(clave, "otro", Seguridad.AUDIENCIA, 1)));
        assertThrows(JwtException.class, () -> decoder.decode(token(clave, Seguridad.EMISOR, "otra", 1)));
        assertThrows(JwtException.class, () -> decoder.decode(token(clave, Seguridad.EMISOR, Seguridad.AUDIENCIA, 0)));
    }

    private static SecretKeySpec clave() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    private String token(SecretKeySpec firmante, String emisor, String audiencia, int segundos) {
        var claims = JwtClaimsSet.builder().issuer(emisor).audience(List.of(audiencia)).subject("0123456789abcdef01234567")
                .issuedAt(ahora.minusSeconds(60)).expiresAt(ahora.plusSeconds(segundos)).build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(firmante))
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
