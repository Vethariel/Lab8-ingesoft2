package co.edu.unal.prestamos.api;

import co.edu.unal.prestamos.data.EquipoEntidad;
import co.edu.unal.prestamos.data.EquipoJpa;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Inventario de equipos del laboratorio, de lectura pública. */
@RestController
public class EquiposController {

    private final EquipoJpa equipos;

    public EquiposController(EquipoJpa equipos) {
        this.equipos = equipos;
    }

    @GetMapping("/api/v1/equipos")
    public List<EquipoEntidad> listar() {
        return equipos.findAll(Sort.by("id"));
    }
}
