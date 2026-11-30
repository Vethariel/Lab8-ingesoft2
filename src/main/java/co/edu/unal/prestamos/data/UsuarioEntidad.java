package co.edu.unal.prestamos.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Fila de la tabla {@code usuario}: quien inicia sesión. La clave se guarda solo como hash. */
@Entity
@Table(name = "usuario")
public class UsuarioEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String usuario;
    @Column(nullable = false)
    private String claveHash;

    protected UsuarioEntidad() {
    }

    public UsuarioEntidad(String usuario, String claveHash) {
        this.usuario = usuario;
        this.claveHash = claveHash;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getClaveHash() {
        return claveHash;
    }
}
