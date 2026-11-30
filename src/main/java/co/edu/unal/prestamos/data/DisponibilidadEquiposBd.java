package co.edu.unal.prestamos.data;

import co.edu.unal.prestamos.domain.DisponibilidadEquipos;
import org.springframework.stereotype.Component;

/**
 * Adaptador que cumple {@link DisponibilidadEquipos} con la tabla {@code equipo}. Reemplaza en la API
 * a {@link DisponibilidadEquiposHttp}, que consulta un servicio externo: el contrato del dominio no cambia.
 */
@Component
public class DisponibilidadEquiposBd implements DisponibilidadEquipos {

    private final EquipoJpa equipos;

    public DisponibilidadEquiposBd(EquipoJpa equipos) {
        this.equipos = equipos;
    }

    @Override
    public boolean estaDisponible(long equipoId) {
        return equipos.findById(equipoId)
                .map(equipo -> EquipoEntidad.DISPONIBLE.equals(equipo.getEstado()))
                .orElse(false);
    }
}
