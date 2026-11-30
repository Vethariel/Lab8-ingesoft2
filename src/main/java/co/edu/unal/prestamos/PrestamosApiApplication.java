package co.edu.unal.prestamos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Arranca la API de préstamos: el dominio de Prestamos-00 servido por HTTP. */
@SpringBootApplication
public class PrestamosApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrestamosApiApplication.class, args);
    }
}
