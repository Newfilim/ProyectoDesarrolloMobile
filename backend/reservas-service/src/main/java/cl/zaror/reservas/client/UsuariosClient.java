package cl.zaror.reservas.client;

import cl.zaror.reservas.dto.ConsultaIds;
import cl.zaror.reservas.dto.UsuarioResponse;
import cl.zaror.reservas.exception.ErrorApi;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

@Component
public class UsuariosClient {
    private final RestClient cliente;

    UsuariosClient(@Value("${USUARIOS_SERVICE_URL:http://127.0.0.1:8081}") String url,
            @Value("${INTERNAL_SERVICE_SECRET}") String secreto) {
        if (secreto.length() < 32) throw new IllegalStateException("INTERNAL_SERVICE_SECRET requiere 32 caracteres.");
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        cliente = RestClient.builder().baseUrl(url).requestFactory(factory)
                .defaultHeader("X-Internal-Service-Secret", secreto).build();
    }

    public UsuarioResponse identidad(String id) {
        try {
            var usuario = cliente.get().uri("/internal/usuarios/{id}", id).retrieve().body(UsuarioResponse.class);
            if (usuario == null || !id.equals(usuario.id()) || usuario.rol() == null) throw ErrorApi.dependencia();
            return usuario;
        } catch (HttpClientErrorException.NotFound ex) {
            throw ErrorApi.ausente();
        } catch (RestClientException ex) {
            throw ErrorApi.dependencia();
        }
    }


    public List<UsuarioResponse> porIds(List<String> ids) {
        if (ids.isEmpty()) return List.of();
        try {
            var usuarios = cliente.post().uri("/internal/usuarios/consultar-por-ids")
                    .contentType(MediaType.APPLICATION_JSON).body(new ConsultaIds(ids)).retrieve()
                    .body(new ParameterizedTypeReference<List<UsuarioResponse>>() {});
            if (usuarios == null) throw ErrorApi.dependencia();
            return usuarios;
        } catch (RestClientException ex) {
            throw ErrorApi.dependencia();
        }
    }
}
