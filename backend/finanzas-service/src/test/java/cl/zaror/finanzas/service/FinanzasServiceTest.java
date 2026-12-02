package cl.zaror.finanzas.service;

import cl.zaror.finanzas.exception.ErrorApi;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FinanzasServiceTest {
    @Test
    void validaFechaEnSantiago() {
        var reloj = Clock.fixed(Instant.parse("2026-12-02T02:00:00Z"), ZoneOffset.UTC);
        var servicio = new FinanzasService(null, null, null, reloj);
        assertEquals("2026-12-01", servicio.fecha("2026-12-01"));
        assertThrows(ErrorApi.class, () -> servicio.fecha("2026-12-02"));
        assertThrows(ErrorApi.class, () -> servicio.fecha("2026-11-31"));
    }

    @Test
    void admiteLongPositivoYVerificaDescripcion() {
        assertEquals(Long.MAX_VALUE, FinanzasService.monto(Long.MAX_VALUE));
        assertThrows(ErrorApi.class, () -> FinanzasService.monto(0L));
        assertThrows(ErrorApi.class, () -> FinanzasService.monto(null));
        assertThrows(ErrorApi.class, () -> FinanzasService.descripcion(" bien ", 5));
        assertEquals("Arriendo", FinanzasService.descripcion("  Arriendo  ", 1));
    }
}
