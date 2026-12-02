package cl.zaror.reservas.service;

import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalendarioTest {
    private final Calendario calendario = new Calendario(Clock.fixed(
            Instant.parse("2026-09-01T12:00:00Z"), ZoneOffset.UTC));

    @Test
    void jornadaOrdinariaYNocturna() {
        assertEquals(14, calendario.bloques(LocalDate.parse("2026-09-03")).size());
        var noche = calendario.bloques(LocalDate.parse("2026-09-04"));
        assertEquals(18, noche.size());
        assertEquals(2, noche.getLast().fin().atZone(Calendario.ZONA).getHour());
        assertEquals(2, calendario.rango(LocalDate.parse("2026-09-04"), noche.get(16).inicio(), noche.getLast().fin()).size());
    }

    @Test
    void omiteLimitesInexistentesOAmbiguos() {
        var noche = calendario.bloques(LocalDate.parse("2026-09-05"));
        assertTrue(noche.size() < 18);
        assertTrue(noche.stream().allMatch(b -> Duration.between(b.inicio(), b.fin()).equals(Duration.ofHours(1))));
    }

    @Test
    void rechazaJornadaPasadaYHoraExactaDelReloj() {
        var reloj = Clock.fixed(Instant.parse("2026-09-05T04:00:00Z"), ZoneOffset.UTC);
        var local = new Calendario(reloj);
        assertFalse(local.esFuturo(LocalDate.parse("2026-09-04"), reloj.instant().plusSeconds(1)));
        assertFalse(local.esFuturo(LocalDate.parse("2026-09-05"), reloj.instant()));
    }
}
