package sg.productos_service;



import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import sg.productos_service.security.JwtService;
/**
 * Pruebas de integración de productos que levantan PostgreSQL temporal y comprueban persistencia y permisos HTTP.
 */

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ProductoPostgresSecurityIntegrationTest {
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
    void guardaEnPostgresYRespetaPermisosDeCrearYEliminar() throws Exception {
        String vendedor = token("vendedor", "ROLE_VENDEDOR");
        String admin = token("admin", "ROLE_ADMIN");
        String producto = """
                {"codigo":"QA-IT-1","nombre":"Producto de prueba","categoria":"Accesorios",
                "descripcion":"Registro aislado","precio":15990,"stock":4,"critico":1,
                "urlImagen":"/imagenes/prueba.jpg","altImagen":"Producto de prueba"}
                """;

        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content(producto)
                        .header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("QA-IT-1"));

        mvc.perform(get("/api/v1/productos/QA-IT-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("QA-IT-1"));

        mvc.perform(delete("/api/v1/productos/QA-IT-1")
                        .header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/v1/productos/QA-IT-1")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
    }

    @Test
    void rechazaEscrituraSinToken() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer token-invalido").content("{}"))
                .andExpect(status().isUnauthorized());

        ReflectionTestUtils.setField(jwt, "expiration", -1L);
        String vencido = jwt.generar("vendedor@test.local", List.of("ROLE_VENDEDOR"));
        ReflectionTestUtils.setField(jwt, "expiration", 86_400_000L);
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + vencido).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void swaggerPublicaLaDefinicionOpenApi() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/productos']").exists());
    }
    // Verifica el caso «token».

    private String token(String correo, String rol) {
        return jwt.generar(correo + "@test.local", List.of(rol));
    }
}
