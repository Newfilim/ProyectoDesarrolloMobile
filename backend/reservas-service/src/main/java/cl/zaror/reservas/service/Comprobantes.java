package cl.zaror.reservas.service;

import cl.zaror.reservas.exception.ErrorApi;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
class Comprobantes {
    private static final long LIMITE = 10L * 1024 * 1024;
    private final Path directorio;

    Comprobantes(@Value("${UPLOAD_DIR}") String ruta) throws IOException {
        Path configurado = Path.of(ruta);
        if (!configurado.isAbsolute()) throw new IllegalStateException("UPLOAD_DIR debe ser absoluto.");
        directorio = Files.createDirectories(configurado).toRealPath();
    }

    String escribir(MultipartFile archivo) {
        if (archivo.isEmpty()) throw ErrorApi.datos();
        if (archivo.getSize() > LIMITE) throw new ErrorApi(HttpStatus.PAYLOAD_TOO_LARGE,
                "ARCHIVO_DEMASIADO_GRANDE", "El archivo excede 10 MiB.");
        byte[] contenido;
        try { contenido = archivo.getBytes(); }
        catch (IOException ex) { throw ErrorApi.interno(); }
        String extension = formato(contenido);
        String nombre = UUID.randomUUID() + extension;
        Path destino = ruta(nombre);
        boolean creado = false;
        try (var salida = Files.newOutputStream(destino, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            creado = true;
            salida.write(contenido);
        } catch (IOException ex) {
            if (creado) limpiar(nombre);
            throw ErrorApi.interno();
        }
        return nombre;
    }

    private static String formato(byte[] contenido) {
        try (var entrada = new MemoryCacheImageInputStream(new ByteArrayInputStream(contenido))) {
            var lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) throw formatoInvalido();
            var lector = lectores.next();
            try {
                String extension = switch (lector.getFormatName()) {
                    case "JPEG", "jpeg" -> ".jpg";
                    case "PNG", "png" -> ".png";
                    default -> throw formatoInvalido();
                };
                lector.setInput(entrada, true, true);
                int ancho = lector.getWidth(0);
                int alto = lector.getHeight(0);
                if (ancho < 1 || alto < 1 || ancho > 6000 || alto > 6000
                        || (long) ancho * alto > 24000000 || lector.read(0) == null) throw formatoInvalido();
                return extension;
            } finally {
                lector.dispose();
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw formatoInvalido();
        }
    }

    boolean existe(String nombre) {
        return nombre != null && Files.isRegularFile(ruta(nombre), LinkOption.NOFOLLOW_LINKS);
    }

    byte[] leer(String nombre) {
        if (!existe(nombre)) throw ErrorApi.ausente();
        try (var entrada = Files.newInputStream(ruta(nombre), LinkOption.NOFOLLOW_LINKS)) {
            byte[] resultado = entrada.readNBytes((int) LIMITE + 1);
            if (resultado.length > LIMITE) throw ErrorApi.interno();
            return resultado;
        } catch (NoSuchFileException ex) {
            throw ErrorApi.ausente();
        } catch (IOException ex) {
            throw ErrorApi.interno();
        }
    }

    void limpiar(String nombre) {
        if (nombre == null) return;
        try { Files.deleteIfExists(ruta(nombre)); }
        catch (IOException ex) { log.warn("No se pudo retirar un comprobante sin referencia."); }
    }

    private Path ruta(String nombre) {
        if (!nombre.matches("[a-f0-9-]{36}\\.(jpg|png)")) throw ErrorApi.interno();
        return directorio.resolve(nombre);
    }

    private static ErrorApi formatoInvalido() {
        return new ErrorApi(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "FORMATO_NO_ADMITIDO", "Se requiere una imagen JPEG o PNG válida.");
    }
}
