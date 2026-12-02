package cl.zaror.usuarios.exception;

import cl.zaror.usuarios.dto.Cuerpo;
import cl.zaror.usuarios.security.Seguridad;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.HttpMediaTypeNotSupportedException;

@RestControllerAdvice
class Errores {
    @ExceptionHandler(ErrorApi.class)
    ResponseEntity<Cuerpo> negocio(ErrorApi error) {
        return ResponseEntity.status(error.estado).body(error.cuerpo());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class,
            MissingServletRequestParameterException.class, MissingServletRequestPartException.class})
    ResponseEntity<Cuerpo> datos() { return negocio(ErrorApi.datos()); }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<Cuerpo> tamano() {
        return negocio(new ErrorApi(HttpStatus.PAYLOAD_TOO_LARGE, "ARCHIVO_DEMASIADO_GRANDE", "El archivo excede 10 MiB."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<Cuerpo> formato() {
        return negocio(new ErrorApi(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "FORMATO_NO_ADMITIDO", "El formato no es admisible."));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    ResponseEntity<Cuerpo> prohibido() { return negocio(Seguridad.prohibido()); }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Cuerpo> inesperado() { return negocio(ErrorApi.interno()); }
}
