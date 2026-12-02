package cl.zaror.reservas.service;

import cl.zaror.reservas.model.Espacio;
import cl.zaror.reservas.repository.EspacioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class Semilla {
    private final EspacioRepository espacios;

    public void cargar() {
        espacios.insert(List.of(
                new Espacio(new ObjectId("000000000000000000000001"), "Quincho", 25, true),
                new Espacio(new ObjectId("000000000000000000000002"), "Sala multiuso", 40, false),
                new Espacio(new ObjectId("000000000000000000000003"), "Piscina", 60, true)));
    }
}
