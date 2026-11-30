package co.edu.unal.prestamos.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code usuario}. */
public interface UsuarioJpa extends JpaRepository<UsuarioEntidad, Long> {

    Optional<UsuarioEntidad> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);
}
