package sg.usuarios_service.controller;



import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sg.usuarios_service.dto.AuthResponse;
import sg.usuarios_service.dto.CambioCredencialesRequest;
import sg.usuarios_service.dto.LoginRequest;
import sg.usuarios_service.dto.PerfilRequest;
import sg.usuarios_service.dto.RegisterRequest;
import sg.usuarios_service.dto.UsuarioDto;
import sg.usuarios_service.service.AuthService;
/**
 * Expone los endpoints REST de usuarios, valida las solicitudes y delega las reglas al servicio.
 */

@RestController
@Validated
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }
    // Normaliza los identificadores, valida duplicados, asigna el rol Cliente, cifra la clave y devuelve un JWT.

    @PostMapping("/register")
    public AuthResponse registrar(@Valid @RequestBody RegisterRequest request) { return service.registrar(request); }
    // Comprueba que la cuenta esté activa y que la contraseña coincida antes de emitir el JWT.

    @PostMapping("/login")
    public AuthResponse iniciar(@Valid @RequestBody LoginRequest request) { return service.iniciar(request); }
    // Emite un JWT nuevo para el usuario autenticado y activo.

    @PostMapping("/refresh")
    public AuthResponse refrescar(@AuthenticationPrincipal String correo) { return service.refrescar(correo); }

    @GetMapping("/me")
    public UsuarioDto perfil(@AuthenticationPrincipal String correo) { return service.obtenerPerfil(correo); }
    // Modifica los datos de perfil del usuario autenticado sin cambiar su rol.

    @PutMapping("/me")
    public UsuarioDto actualizarPerfil(@AuthenticationPrincipal String correo,
                                       @Valid @RequestBody PerfilRequest request) {
        return service.actualizarPerfil(correo, request);
    }
    // Verifica la clave actual y actualiza correo o contraseña con las reglas definidas.

    @PostMapping("/credentials")
    public AuthResponse actualizarCredenciales(@AuthenticationPrincipal String correo,
                                                @Valid @RequestBody CambioCredencialesRequest request) {
        return service.actualizarCredenciales(correo, request);
    }
}
