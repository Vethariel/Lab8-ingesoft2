package co.edu.unal.prestamos.data;

import co.edu.unal.prestamos.domain.Notificador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Adaptador que cumple {@link Notificador} escribiendo el aviso en el registro de la API. */
@Component
public class NotificadorRegistro implements Notificador {

    private static final Logger REGISTRO = LoggerFactory.getLogger(NotificadorRegistro.class);

    @Override
    public void notificar(String estudianteId, String mensaje) {
        REGISTRO.info("Aviso para {}: {}", estudianteId, mensaje);
    }
}
