package co.edu.unal.prestamos.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Acceso a la tabla {@code prestamo} y a su secuencia. */
public interface PrestamoJpa extends JpaRepository<PrestamoEntidad, Long> {

    @Query(value = "SELECT nextval('prestamo_seq')", nativeQuery = true)
    long siguienteId();

    List<PrestamoEntidad> findByEstudianteIdOrderByIdAsc(String estudianteId);
}
