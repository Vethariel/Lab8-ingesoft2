package co.edu.unal.prestamos.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Cuerpo de {@code POST /api/v1/prestamos}: el estudiante es quien inició sesión. */
public record SolicitudPrestamo(@NotNull @Positive Long equipoId) {
}
