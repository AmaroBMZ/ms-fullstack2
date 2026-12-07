package sg.ordenes_service;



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

import sg.ordenes_service.security.JwtService;
/**
 * Pruebas de integración de ordenes que levantan PostgreSQL temporal y comprueban persistencia y permisos HTTP.
 */

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class EncomiendaPostgresSecurityIntegrationTest {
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
    void clienteCreaPedidoYLoConsultaDesdePostgres() throws Exception {
        String cliente = jwt.generar("cliente@test.local", List.of("ROLE_CLIENTE"));
        String pedido = """
                {"nombreCliente":"Cliente de prueba","correoCliente":"otro@test.local",
                "direccionEnvio":"Calle de prueba 100","detallePedido":"[]","total":15990}
                """;

        mvc.perform(post("/api/v1/encomiendas").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + cliente).content(pedido))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correoCliente").value("cliente@test.local"))
                .andExpect(jsonPath("$.codigoSeguimiento").isNotEmpty());

        mvc.perform(get("/api/v1/encomiendas/mias").header("Authorization", "Bearer " + cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correoCliente").value("cliente@test.local"));
    }

    @Test
    void requiereTokenParaVerHistorialPersonal() throws Exception {
        mvc.perform(get("/api/v1/encomiendas/mias"))
                .andExpect(status().isUnauthorized());
    }
}
