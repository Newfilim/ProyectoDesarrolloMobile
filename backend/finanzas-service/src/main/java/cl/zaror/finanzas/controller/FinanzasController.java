package cl.zaror.finanzas.controller;

import cl.zaror.finanzas.dto.CrearGasto;
import cl.zaror.finanzas.dto.CrearIngreso;
import cl.zaror.finanzas.dto.GastoPorCategoriaResponse;
import cl.zaror.finanzas.dto.GastoResponse;
import cl.zaror.finanzas.dto.IngresoResponse;
import cl.zaror.finanzas.dto.ResumenFinancieroResponse;
import cl.zaror.finanzas.service.FinanzasService;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearer")
@RequiredArgsConstructor
class FinanzasController {
    private final FinanzasService servicio;

    @GetMapping("/ingresos")
    List<IngresoResponse> ingresos() { return servicio.ingresos(); }

    @PostMapping("/ingresos")
    @ResponseStatus(HttpStatus.CREATED)
    IngresoResponse crearIngreso(@RequestBody CrearIngreso datos) { return servicio.crear(datos); }

    @GetMapping("/gastos")
    List<GastoResponse> gastos() { return servicio.gastos(); }

    @PostMapping("/gastos")
    @ResponseStatus(HttpStatus.CREATED)
    GastoResponse crearGasto(@RequestBody CrearGasto datos) { return servicio.crear(datos); }

    @GetMapping("/finanzas/resumen")
    ResumenFinancieroResponse resumen() { return servicio.resumen(); }

    @GetMapping("/finanzas/gastos-por-categoria")
    List<GastoPorCategoriaResponse> porCategoria() { return servicio.porCategoria(); }
}
