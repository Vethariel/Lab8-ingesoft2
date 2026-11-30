package co.edu.unal.prestamos.data;

import co.edu.unal.prestamos.domain.Prestamo;
import co.edu.unal.prestamos.domain.PrestamoRepository;
import org.springframework.stereotype.Component;

/** Adaptador que cumple {@link PrestamoRepository} con la base de datos. */
@Component
public class PrestamoRepositoryBd implements PrestamoRepository {

    private final PrestamoJpa prestamos;

    public PrestamoRepositoryBd(PrestamoJpa prestamos) {
        this.prestamos = prestamos;
    }

    @Override
    public long siguienteId() {
        return prestamos.siguienteId();
    }

    @Override
    public void guardar(Prestamo prestamo) {
        prestamos.save(PrestamoEntidad.desde(prestamo));
    }
}
