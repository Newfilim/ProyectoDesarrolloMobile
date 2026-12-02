package cl.zaror.reservas.service;

import cl.zaror.reservas.exception.ErrorApi;
import cl.zaror.reservas.model.Bloque;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class Calendario {
    static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private final Clock reloj;


    static LocalDate fecha(String valor) {
        if (valor == null || !valor.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw ErrorApi.datos();
        try { return LocalDate.parse(valor); }
        catch (DateTimeParseException ex) { throw ErrorApi.datos(); }
    }

    static Instant instante(String valor) {
        if (valor == null || !valor.endsWith("Z")) throw ErrorApi.datos();
        try { return Instant.parse(valor); }
        catch (DateTimeParseException ex) { throw ErrorApi.datos(); }
    }

    List<Bloque> bloques(LocalDate fecha) {
        var dia = fecha.getDayOfWeek();
        int cierre = dia == DayOfWeek.FRIDAY || dia == DayOfWeek.SATURDAY ? 26 : 22;
        var apertura = fecha.atTime(8, 0);
        List<Bloque> resultado = new ArrayList<>();
        for (int hora = 8; hora < cierre; hora++) {
            Instant inicio = limite(apertura.plusHours(hora - 8));
            Instant fin = limite(apertura.plusHours(hora - 7));
            if (inicio != null && fin != null && Duration.between(inicio, fin).equals(Duration.ofHours(1))) {
                resultado.add(new Bloque(inicio, fin));
            }
        }
        return resultado;
    }

    List<Bloque> rango(LocalDate fecha, Instant inicio, Instant fin) {
        if (!esFuturo(fecha, inicio) || !fin.isAfter(inicio)) throw ErrorApi.datos();
        List<Bloque> rango = new ArrayList<>();
        Instant extremo = inicio;
        for (Bloque bloque : bloques(fecha)) {
            if (bloque.inicio().equals(extremo)) {
                rango.add(bloque);
                extremo = bloque.fin();
                if (extremo.equals(fin)) return rango;
            }
        }
        throw ErrorApi.datos();
    }

    boolean esFuturo(LocalDate fecha, Instant inicio) {
        Instant ahora = reloj.instant();
        return !fecha.isBefore(ahora.atZone(ZONA).toLocalDate()) && inicio.isAfter(ahora);
    }

    private static Instant limite(LocalDateTime hora) {
        var offsets = ZONA.getRules().getValidOffsets(hora);
        return offsets.size() == 1 ? hora.toInstant(offsets.getFirst()) : null;
    }
}
