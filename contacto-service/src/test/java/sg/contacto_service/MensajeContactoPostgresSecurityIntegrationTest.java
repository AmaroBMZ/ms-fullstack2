package sg.contacto_service;



import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import sg.contacto_service.security.JwtService;
/**
 * Pruebas de integración de contacto que levantan PostgreSQL temporal y comprueban persistencia y permisos HTTP.
 */

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class MensajeContactoPostgresSecurityIntegrationTest {
    private static final String JWT_SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configurarPostgres(DynamicPropertyRegistry propiedades) {
        propiedades.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        propiedades.add("spring.datasource.username", POSTGRES::getUsername);
        propiedades.add("spring.datasource.password", POSTGRES::getPassword);
        propiedades.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        propiedades.add("jwt.secret", () -> JWT_SECRET);
    }

    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;

    @Test
    void mensajePublicoSePersisteYListadoExigePermiso() throws Exception {
        String cuerpo = """
                {"nombre":"Contacto de prueba","correo":"cliente@test.local",
                "asunto":"Consulta de integración","mensaje":"Mensaje almacenado en PostgreSQL temporal."}
                """;

        mvc.perform(post("/api/v1/mensajes").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.asunto").value("Consulta de integración"));

        mvc.perform(get("/api/v1/mensajes"))
                .andExpect(status().isUnauthorized());

        String vendedor = jwt.generar("vendedor@test.local", List.of("ROLE_VENDEDOR"));
        mvc.perform(get("/api/v1/mensajes").header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correo").value("cliente@test.local"));
    }
}
