package co.edu.unal.prestamos.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo del registro y del inicio de sesión. */
public record Credenciales(
        @NotBlank @Size(max = 50) String usuario,
        @NotBlank @Size(min = 8, max = 72) String clave) {
}
