package co.edu.unal.prestamos.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SeguridadTest {

    @Test
    void llaveJwt_conSecretoCorto_fallaConUnMensajeClaro() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new Seguridad().llaveJwt("corto"));

        assertEquals("JWT_SECRET debe tener al menos 32 caracteres", error.getMessage());
    }
}
