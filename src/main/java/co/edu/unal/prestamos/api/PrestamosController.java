package co.edu.unal.prestamos.api;

import co.edu.unal.prestamos.data.PrestamoEntidad;
import co.edu.unal.prestamos.data.PrestamoJpa;
import co.edu.unal.prestamos.domain.Prestamo;
import co.edu.unal.prestamos.domain.SolicitarPrestamo;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Préstamos del estudiante que inició sesión. Crear uno ejecuta el caso de uso del dominio. */
@RestController
@RequestMapping("/api/v1/prestamos")
public class PrestamosController {

    private final SolicitarPrestamo solicitarPrestamo;
    private final PrestamoJpa prestamos;

    public PrestamosController(SolicitarPrestamo solicitarPrestamo, PrestamoJpa prestamos) {
        this.solicitarPrestamo = solicitarPrestamo;
        this.prestamos = prestamos;
    }

    @PostMapping
    public ResponseEntity<PrestamoRespuesta> solicitar(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody SolicitudPrestamo solicitud) {
        Prestamo prestamo = solicitarPrestamo.ejecutar(token.getSubject(), solicitud.equipoId());
        return ResponseEntity.created(URI.create("/api/v1/prestamos/" + prestamo.getId()))
                .body(PrestamoRespuesta.desde(prestamo));
    }

    @GetMapping
    public List<PrestamoRespuesta> misPrestamos(@AuthenticationPrincipal Jwt token) {
        return prestamos.findByEstudianteIdOrderByIdAsc(token.getSubject()).stream()
                .map(PrestamoRespuesta::desde)
                .toList();
    }
}
