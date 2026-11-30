package co.edu.unal.prestamos.api;

import co.edu.unal.prestamos.domain.DisponibilidadEquipos;
import co.edu.unal.prestamos.domain.Notificador;
import co.edu.unal.prestamos.domain.PrestamoRepository;
import co.edu.unal.prestamos.domain.SolicitarPrestamo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Crea los casos de uso del dominio, que no conoce Spring, con los adaptadores de la capa data. */
@Configuration
public class CasosDeUso {

    @Bean
    SolicitarPrestamo solicitarPrestamo(DisponibilidadEquipos disponibilidad, PrestamoRepository repositorio,
            Notificador notificador) {
        return new SolicitarPrestamo(disponibilidad, repositorio, notificador);
    }
}
