package co.edu.unal.prestamos.data;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Fila de la tabla {@code equipo}: un equipo del laboratorio y si se puede prestar. */
@Entity
@Table(name = "equipo")
public class EquipoEntidad {

    public static final String DISPONIBLE = "disponible";

    @Id
    private Long id;
    private String nombre;
    private String estado;

    protected EquipoEntidad() {
    }

    public EquipoEntidad(Long id, String nombre, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEstado() {
        return estado;
    }
}
