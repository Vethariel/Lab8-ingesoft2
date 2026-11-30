package co.edu.unal.prestamos.data;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Carga el inventario de equipos del laboratorio la primera vez que la base de datos está vacía. */
@Component
public class EquiposIniciales implements ApplicationRunner {

    private final EquipoJpa equipos;

    public EquiposIniciales(EquipoJpa equipos) {
        this.equipos = equipos;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        if (equipos.count() > 0) {
            return;
        }
        equipos.saveAll(List.of(
                new EquipoEntidad(1L, "Portátil Lenovo ThinkPad", EquipoEntidad.DISPONIBLE),
                new EquipoEntidad(2L, "Portátil Dell Latitude", EquipoEntidad.DISPONIBLE),
                new EquipoEntidad(3L, "Proyector Epson", EquipoEntidad.DISPONIBLE),
                new EquipoEntidad(4L, "Arduino Uno", "mantenimiento")));
    }
}
