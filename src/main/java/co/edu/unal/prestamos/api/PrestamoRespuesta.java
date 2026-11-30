package co.edu.unal.prestamos.api;

import co.edu.unal.prestamos.data.PrestamoEntidad;
import co.edu.unal.prestamos.domain.EstadoPrestamo;
import co.edu.unal.prestamos.domain.Prestamo;
import java.time.LocalDate;

/** Representación JSON de un préstamo. */
public record PrestamoRespuesta(long id, String estudianteId, long equipoId, EstadoPrestamo estado,
        LocalDate fechaLimite, int renovaciones) {

    static PrestamoRespuesta desde(Prestamo p) {
        return new PrestamoRespuesta(p.getId(), p.getEstudianteId(), p.getEquipoId(), p.getEstado(),
                p.getFechaLimite(), p.getRenovaciones());
    }

    static PrestamoRespuesta desde(PrestamoEntidad p) {
        return new PrestamoRespuesta(p.getId(), p.getEstudianteId(), p.getEquipoId(), p.getEstado(),
                p.getFechaLimite(), p.getRenovaciones());
    }
}
