package cl.zaror.finanzas.service;

import cl.zaror.finanzas.model.CategoriaGasto;
import cl.zaror.finanzas.model.Gasto;
import cl.zaror.finanzas.model.Ingreso;
import cl.zaror.finanzas.repository.GastoRepository;
import cl.zaror.finanzas.repository.IngresoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class Semilla {
    private final IngresoRepository ingresos;
    private final GastoRepository gastos;

    public void cargar() {
        ingresos.insert(List.of(
                new Ingreso(id(1), "Arriendo de quincho", 160000L, "2026-11-02"),
                new Ingreso(id(2), "Arriendo de piscina", 100000L, "2026-11-04"),
                new Ingreso(id(3), "Otros arriendos", 40000L, "2026-11-06")));
        gastos.insert(List.of(
                new Gasto(id(1), "Pago de electricidad", 40000L, "2026-11-01", CategoriaGasto.SERVICIOS_BASICOS),
                new Gasto(id(2), "Productos de limpieza", 25000L, "2026-11-02", CategoriaGasto.LIMPIEZA),
                new Gasto(id(3), "Compra de insumos", 20000L, "2026-11-03", CategoriaGasto.INSUMOS),
                new Gasto(id(4), "Reparación de instalaciones", 30000L, "2026-11-04", CategoriaGasto.MANTENIMIENTO),
                new Gasto(id(5), "Mejoras del quincho", 35000L, "2026-11-05", CategoriaGasto.MEJORAS),
                new Gasto(id(6), "Gastos administrativos", 10000L, "2026-11-06", CategoriaGasto.OTROS)));
    }

    private static ObjectId id(int numero) {
        return new ObjectId("0".repeat(23) + numero);
    }
}
