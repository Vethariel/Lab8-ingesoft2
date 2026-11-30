package co.edu.unal.prestamos.api;

import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** Emite los JWT firmados con {@code JWT_SECRET}: el sujeto es el usuario. */
@Component
public class Tokens {

    private final JwtEncoder codificador;
    private final Duration vigencia;

    public Tokens(JwtEncoder codificador, @Value("${app.jwt.minutos}") long minutos) {
        this.codificador = codificador;
        this.vigencia = Duration.ofMinutes(minutos);
    }

    public String emitir(String usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("prestamos-api")
                .subject(usuario)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(vigencia))
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificador.encode(JwtEncoderParameters.from(encabezado, datos)).getTokenValue();
    }

    public long segundosDeVigencia() {
        return vigencia.toSeconds();
    }
}
