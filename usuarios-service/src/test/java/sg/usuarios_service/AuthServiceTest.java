package sg.usuarios_service;



import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import sg.usuarios_service.dto.AuthResponse;
import sg.usuarios_service.dto.LoginRequest;
import sg.usuarios_service.dto.RegisterRequest;
import sg.usuarios_service.model.Rol;
import sg.usuarios_service.model.Usuario;
import sg.usuarios_service.repository.RolRepository;
import sg.usuarios_service.repository.UsuarioRepository;
import sg.usuarios_service.security.JwtService;
import sg.usuarios_service.service.AuthService;
/**
 * Pruebas unitarias de usuarios que comprueban reglas de negocio con dependencias simuladas.
 */

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private UsuarioRepository usuarios;
    @Mock private RolRepository roles;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @InjectMocks private AuthService service;

    @Test
    void registrarNormalizaIdentificadoresYAsignaRolCliente() {
        RegisterRequest request = new RegisterRequest(" 123456785 ", " Persona ", " Prueba ",
                "PERSONA@EXAMPLE.COM", "ClaveSegura123!", null, " Calle 1 ", " Región ", " Comuna ",
                LocalDate.of(2000, 1, 1));
        when(usuarios.existsByCorreoIgnoreCase("persona@example.com")).thenReturn(false);
        when(usuarios.existsByRunIgnoreCase("123456785")).thenReturn(false);
        when(roles.findByNombre("ROLE_CLIENTE")).thenReturn(Optional.of(new Rol("ROLE_CLIENTE")));
        when(passwordEncoder.encode("ClaveSegura123!")).thenReturn("hash");
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(4L);
            return usuario;
        });
        when(jwtService.generar(eq("persona@example.com"), eq(List.of("ROLE_CLIENTE")))).thenReturn("token-prueba");

        AuthResponse respuesta = service.registrar(request);

        assertEquals("persona@example.com", respuesta.usuario().correo());
        assertEquals("123456785", respuesta.usuario().run());
        assertEquals("token-prueba", respuesta.token());
        verify(passwordEncoder).encode("ClaveSegura123!");
        verify(usuarios).save(any(Usuario.class));
    }

    @Test
    void registrarRechazaCorreoDuplicado() {
        RegisterRequest request = registroValido();
        when(usuarios.existsByCorreoIgnoreCase("persona@example.com")).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.registrar(request));

        assertEquals(409, error.getStatusCode().value());
        verify(usuarios, never()).save(any());
    }

    @Test
    void iniciarRechazaClaveIncorrecta() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("persona@example.com");
        usuario.setPassword("hash");
        usuario.setActivo(true);
        when(usuarios.findByCorreoIgnoreCase("persona@example.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("incorrecta", "hash")).thenReturn(false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.iniciar(new LoginRequest("PERSONA@EXAMPLE.COM", "incorrecta")));

        assertEquals(401, error.getStatusCode().value());
        verify(jwtService, never()).generar(any(), any());
    }

    @Test
    void registrarRechazaClaveFueraDeRango() {
        RegisterRequest request = new RegisterRequest("123456785", "Persona", "Prueba", "persona@example.com",
                "corta", null, "Calle 1", "Región", "Comuna", LocalDate.of(2000, 1, 1));

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.registrar(request));

        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(usuarios, roles, passwordEncoder, jwtService);
    }
    // Verifica el caso «registro Valido».

    private RegisterRequest registroValido() {
        return new RegisterRequest("123456785", "Persona", "Prueba", "PERSONA@EXAMPLE.COM",
                "ClaveSegura123!", null, "Calle 1", "Región", "Comuna", LocalDate.of(2000, 1, 1));
    }
}
