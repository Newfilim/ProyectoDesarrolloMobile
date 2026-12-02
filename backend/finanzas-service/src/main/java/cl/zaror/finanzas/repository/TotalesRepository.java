package cl.zaror.finanzas.repository;

import cl.zaror.finanzas.dto.Totales;
import cl.zaror.finanzas.model.CategoriaGasto;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TotalesRepository {
    private final MongoTemplate mongo;


    public Totales resumen() {
        return new Totales(total("ingresos"), total("gastos"));
    }

    private long total(String coleccion) {
        Document resultado = mongo.getCollection(coleccion).aggregate(List.of(agrupar(null))).first();
        return resultado == null ? 0L : entero(resultado);
    }

    public Map<CategoriaGasto, Long> porCategoria() {
        var resultado = new EnumMap<CategoriaGasto, Long>(CategoriaGasto.class);
        for (Document fila : mongo.getCollection("gastos").aggregate(List.of(agrupar("$categoria")))) {
            resultado.put(CategoriaGasto.valueOf(fila.getString("_id")), entero(fila));
        }
        return resultado;
    }

    private static Document agrupar(String clave) {
        // Decimal128 evita que MongoDB promueva un total Int64 desbordado a double.
        return new Document("$group", new Document("_id", clave)
                .append("total", new Document("$sum", new Document("$toDecimal", "$monto"))));
    }

    private static long entero(Document resultado) {
        return resultado.get("total", Decimal128.class).bigDecimalValue().longValueExact();
    }
}
