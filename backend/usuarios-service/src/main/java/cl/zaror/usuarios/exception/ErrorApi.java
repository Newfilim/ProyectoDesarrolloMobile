package cl.zaror.usuarios.exception;

import cl.zaror.usuarios.dto.Cuerpo;
import org.springframework.http.HttpStatus;

public class ErrorApi extends RuntimeException {
    public final HttpStatus estado;
    final String codigo;

    public ErrorApi(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public static ErrorApi datos() { return new ErrorApi(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "La solicitud contiene datos inválidos."); }
    public static ErrorApi sesion() { return new ErrorApi(HttpStatus.UNAUTHORIZED, "SESION_INVALIDA", "La sesión o las credenciales no son válidas."); }
    public static ErrorApi ausente() { return new ErrorApi(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "El recurso no existe."); }
    public static ErrorApi dependencia() { return new ErrorApi(HttpStatus.SERVICE_UNAVAILABLE, "DEPENDENCIA_NO_DISPONIBLE", "Una dependencia no está disponible."); }
    public static ErrorApi conflicto(String codigo, String mensaje) { return new ErrorApi(HttpStatus.CONFLICT, codigo, mensaje); }
    public static ErrorApi interno() { return new ErrorApi(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO", "No se pudo completar la operación."); }
    public Cuerpo cuerpo() { return new Cuerpo(estado.value(), codigo, getMessage()); }
}
