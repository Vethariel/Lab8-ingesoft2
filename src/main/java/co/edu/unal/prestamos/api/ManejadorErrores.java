package co.edu.unal.prestamos.api;

import co.edu.unal.prestamos.domain.EquipoNoDisponible;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduce los errores del dominio a respuestas HTTP con cuerpo {@code application/problem+json}. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(EquipoNoDisponible.class)
    ProblemDetail equipoNoDisponible(EquipoNoDisponible error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
    }
}
