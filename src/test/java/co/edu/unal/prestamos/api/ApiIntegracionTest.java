package co.edu.unal.prestamos.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prueba de integración de la API completa, con H2 en memoria: seguridad, controladores,
 * caso de uso del dominio y adaptadores JPA.
 */
@SpringBootTest(properties = "JWT_SECRET=secreto-de-prueba-de-al-menos-32-caracteres")
@AutoConfigureMockMvc
class ApiIntegracionTest {

    private static final long EQUIPO_DISPONIBLE = 1;
    private static final long EQUIPO_EN_MANTENIMIENTO = 4;
    private static final long EQUIPO_INEXISTENTE = 999;

    @Autowired
    private MockMvc mvc;

    @Test
    void salud_respondeOkSinAutenticacion() throws Exception {
        mvc.perform(get("/api/v1/salud"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ok"));
    }

    @Test
    void equipos_esPublicoYTraeElInventarioInicial() throws Exception {
        mvc.perform(get("/api/v1/equipos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[3].estado").value("mantenimiento"));
    }

    @Test
    void flujoPrincipal_registroLoginYSolicitudDePrestamo() throws Exception {
        String token = registrarEIniciarSesion("ana");

        mvc.perform(post("/api/v1/prestamos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipoId\": " + EQUIPO_DISPONIBLE + "}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.estudianteId").value("ana"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        mvc.perform(get("/api/v1/prestamos").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].equipoId").value(EQUIPO_DISPONIBLE));
    }

    @Test
    void prestamo_sinToken_responde401() throws Exception {
        mvc.perform(post("/api/v1/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipoId\": 1}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void prestamo_conTokenFalso_responde401() throws Exception {
        mvc.perform(get("/api/v1/prestamos").header("Authorization", "Bearer no.es.un-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void prestamo_deEquipoEnMantenimientoOInexistente_responde409() throws Exception {
        String token = registrarEIniciarSesion("beto");

        for (long equipo : new long[] {EQUIPO_EN_MANTENIMIENTO, EQUIPO_INEXISTENTE}) {
            mvc.perform(post("/api/v1/prestamos").header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"equipoId\": " + equipo + "}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("Equipo " + equipo + " no disponible"));
        }
    }

    @Test
    void prestamo_sinEquipo_responde400() throws Exception {
        String token = registrarEIniciarSesion("carla");

        mvc.perform(post("/api/v1/prestamos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registro_deUsuarioRepetido_responde409() throws Exception {
        registrar("dora");

        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales("dora", "otra-clave-larga")))
                .andExpect(status().isConflict());
    }

    @Test
    void login_conClaveIncorrecta_responde401() throws Exception {
        registrar("eva");

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales("eva", "clave-equivocada")))
                .andExpect(status().isUnauthorized());
    }

    private void registrar(String usuario) throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales(usuario, "clave-de-prueba")))
                .andExpect(status().isCreated());
    }

    private String registrarEIniciarSesion(String usuario) throws Exception {
        registrar(usuario);
        String cuerpo = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales(usuario, "clave-de-prueba")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.token");
    }

    private static String credenciales(String usuario, String clave) {
        return "{\"usuario\": \"" + usuario + "\", \"clave\": \"" + clave + "\"}";
    }
}
