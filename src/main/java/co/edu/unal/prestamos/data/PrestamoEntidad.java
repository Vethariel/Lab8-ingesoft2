package co.edu.unal.prestamos.data;

import co.edu.unal.prestamos.domain.EstadoPrestamo;
import co.edu.unal.prestamos.domain.Prestamo;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Fila de la tabla {@code prestamo}: copia el estado del agregado {@link Prestamo}. */
@Entity
@Table(name = "prestamo")
public class PrestamoEntidad {

    @Id
    private Long id;
    private String estudianteId;
    private Long equipoId;
    @Enumerated(EnumType.STRING)
    private EstadoPrestamo estado;
    private LocalDate fechaLimite;
    private int renovaciones;

    protected PrestamoEntidad() {
    }

    static PrestamoEntidad desde(Prestamo prestamo) {
        PrestamoEntidad fila = new PrestamoEntidad();
        fila.id = prestamo.getId();
        fila.estudianteId = prestamo.getEstudianteId();
        fila.equipoId = prestamo.getEquipoId();
        fila.estado = prestamo.getEstado();
        fila.fechaLimite = prestamo.getFechaLimite();
        fila.renovaciones = prestamo.getRenovaciones();
        return fila;
    }

    public Long getId() {
        return id;
    }

    public String getEstudianteId() {
        return estudianteId;
    }

    public Long getEquipoId() {
        return equipoId;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public int getRenovaciones() {
        return renovaciones;
    }
}
