package sg.usuarios_service;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import sg.usuarios_service.security.JwtService;
/**
 * Pruebas unitarias de usuarios que comprueban reglas de negocio con dependencias simuladas.
 */

class JwtServiceTest {
    private static final String JWT_SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @Test
    void generaYValidaSujetoYRoles() {
        JwtService servicio = servicio(60_000);
        String token = servicio.generar("cliente@test.local", List.of("ROLE_CLIENTE"));

        assertEquals("cliente@test.local", servicio.validar(token).getSubject());
        assertEquals(List.of("ROLE_CLIENTE"), servicio.validar(token).get("roles", List.class));
    }

    @Test
    void rechazaFirmaAlterada() {
        JwtService servicio = servicio(60_000);
        String token = servicio.generar("cliente@test.local", List.of("ROLE_CLIENTE"));
        char reemplazo = token.charAt(token.length() - 1) == 'A' ? 'B' : 'A';
        String alterado = token.substring(0, token.length() - 1) + reemplazo;

        assertThrows(JwtException.class, () -> servicio.validar(alterado));
    }

    @Test
    void rechazaTokenVencido() {
        JwtService servicio = servicio(-1);
        String token = servicio.generar("cliente@test.local", List.of("ROLE_CLIENTE"));

        assertThrows(ExpiredJwtException.class, () -> servicio.validar(token));
    }
    // Verifica el caso «servicio».

    private JwtService servicio(long vigenciaMillis) {
        JwtService servicio = new JwtService();
        ReflectionTestUtils.setField(servicio, "secret", JWT_SECRET);
        ReflectionTestUtils.setField(servicio, "expiration", vigenciaMillis);
        return servicio;
    }
}
