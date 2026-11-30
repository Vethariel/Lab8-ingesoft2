package co.edu.unal.prestamos.data;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code equipo}. */
public interface EquipoJpa extends JpaRepository<EquipoEntidad, Long> {
}
