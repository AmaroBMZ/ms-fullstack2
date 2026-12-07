package sg.usuarios_service;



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

import sg.usuarios_service.security.JwtService;

@Testcontainers
@SpringBootTest(properties = {
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.seed.admin.password=AdminTemporal123!",
        "app.seed.seller.password=VendedorTemporal123!"
})
/**
 * Pruebas de integración de usuarios que levantan PostgreSQL temporal y comprueban persistencia y permisos HTTP.
 */
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class UsuarioPostgresSecurityIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configurarPostgres(DynamicPropertyRegistry propiedades) {
        propiedades.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        propiedades.add("spring.datasource.username", POSTGRES::getUsername);
        propiedades.add("spring.datasource.password", POSTGRES::getPassword);
        propiedades.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;

    @Test
    void adminPuedePersistirYListarUsuarioPeroClienteNoPuedeListar() throws Exception {
        String cliente = jwt.generar("cliente@test.local", List.of("ROLE_CLIENTE"));
        String admin = jwt.generar("admin@sikosis.cl", List.of("ROLE_ADMIN"));
        String usuario = """
                {"run":"765432101","nombre":"Usuario","apellidos":"Temporal",
                "correo":"nuevo@test.local","clave":"ClaveTemporal123!","telefono":"+56912345678",
                "direccion":"Calle temporal 1","region":"Metropolitana de Santiago","comuna":"Santiago",
                "nacimiento":"2000-01-01","activo":true,"rol":"ROLE_CLIENTE"}
                """;

        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + cliente))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + admin).content(usuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("nuevo@test.local"));

        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.correo == 'nuevo@test.local')]" ).isNotEmpty());
    }

    @Test
    void requiereTokenParaListarUsuarios() throws Exception {
        mvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void renuevaJwtSoloConTokenVigenteYUsuarioActivo() throws Exception {
        String admin = jwt.generar("admin@sikosis.cl", List.of("ROLE_ADMIN"));

        mvc.perform(post("/api/auth/refresh").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.correo").value("admin@sikosis.cl"));

        mvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isUnauthorized());
    }
}
