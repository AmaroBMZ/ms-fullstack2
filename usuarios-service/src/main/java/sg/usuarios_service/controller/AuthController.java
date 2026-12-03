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

@RestController
@Validated
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/register")
    public AuthResponse registrar(@Valid @RequestBody RegisterRequest request) { return service.registrar(request); }

    @PostMapping("/login")
    public AuthResponse iniciar(@Valid @RequestBody LoginRequest request) { return service.iniciar(request); }

    @GetMapping("/me")
    public UsuarioDto perfil(@AuthenticationPrincipal String correo) { return service.obtenerPerfil(correo); }

    @PutMapping("/me")
    public UsuarioDto actualizarPerfil(@AuthenticationPrincipal String correo,
                                       @Valid @RequestBody PerfilRequest request) {
        return service.actualizarPerfil(correo, request);
    }

    @PostMapping("/credentials")
    public AuthResponse actualizarCredenciales(@AuthenticationPrincipal String correo,
                                                @Valid @RequestBody CambioCredencialesRequest request) {
        return service.actualizarCredenciales(correo, request);
    }
}
