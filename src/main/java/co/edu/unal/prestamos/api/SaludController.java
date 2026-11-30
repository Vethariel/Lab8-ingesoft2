package co.edu.unal.prestamos.api;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de salud: responde 200 sin autenticación si la API está en pie. */
@RestController
public class SaludController {

    @GetMapping("/api/v1/salud")
    public Map<String, String> salud() {
        return Map.of("estado", "ok");
    }
}
