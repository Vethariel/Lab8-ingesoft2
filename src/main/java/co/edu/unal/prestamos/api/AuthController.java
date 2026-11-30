package co.edu.unal.prestamos.api;

import co.edu.unal.prestamos.data.UsuarioEntidad;
import co.edu.unal.prestamos.data.UsuarioJpa;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Registro de usuarios e inicio de sesión, que entrega el JWT para las demás operaciones. */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UsuarioJpa usuarios;
    private final PasswordEncoder hashes;
    private final Tokens tokens;

    public AuthController(UsuarioJpa usuarios, PasswordEncoder hashes, Tokens tokens) {
        this.usuarios = usuarios;
        this.hashes = hashes;
        this.tokens = tokens;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> registrar(@Valid @RequestBody Credenciales credenciales) {
        if (usuarios.existsByUsuario(credenciales.usuario())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        usuarios.save(new UsuarioEntidad(credenciales.usuario(), hashes.encode(credenciales.clave())));
        return Map.of("usuario", credenciales.usuario());
    }

    @PostMapping("/login")
    public Map<String, Object> iniciarSesion(@Valid @RequestBody Credenciales credenciales) {
        UsuarioEntidad usuario = usuarios.findByUsuario(credenciales.usuario())
                .filter(u -> hashes.matches(credenciales.clave(), u.getClaveHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Usuario o clave incorrectos"));
        return Map.of(
                "token", tokens.emitir(usuario.getUsuario()),
                "tipo", "Bearer",
                "expiraEn", tokens.segundosDeVigencia());
    }
}
