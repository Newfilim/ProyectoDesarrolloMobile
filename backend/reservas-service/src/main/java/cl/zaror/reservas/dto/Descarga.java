package cl.zaror.reservas.dto;

import org.springframework.http.MediaType;

public record Descarga(MediaType tipo, byte[] contenido) {}
