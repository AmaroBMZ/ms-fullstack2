package sg.usuarios_service.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.usuarios_service.model.Usuario;
import sg.usuarios_service.service.UsuarioService;
import sg.usuarios_service.security.JwtTokenService;
import sg.usuarios_service.model.TipoUsuario;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
@RestController @RequestMapping("/api/v1/usuarios") @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class UsuarioController {
    private final UsuarioService service;
    private final JwtTokenService tokens;
    public UsuarioController(UsuarioService service, JwtTokenService tokens) { this.service = service; this.tokens = tokens; }
    @GetMapping @SecurityRequirement(name = "bearerAuth") public List<Usuario> listar() { return service.listar(); }
    @GetMapping("/{id}") @SecurityRequirement(name = "bearerAuth") public Usuario obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping public Usuario crear(@Valid @RequestBody Usuario x) { x.setTipo(TipoUsuario.CLIENTE); return service.crear(x); }
    @PostMapping("/admin") @SecurityRequirement(name = "bearerAuth") public Usuario crearAdmin(@Valid @RequestBody Usuario x) { return service.crear(x); }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest x) { return tokens.emitir(service.autenticar(x.correo(), x.clave())); }
    @PutMapping("/me") @SecurityRequirement(name = "bearerAuth")
    public AuthResponse actualizarMiCuenta(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ActualizarCuentaRequest cambios) {
        return tokens.emitir(service.actualizarCuenta(jwt.getSubject(), cambios));
    }
    @PutMapping("/{id}") @SecurityRequirement(name = "bearerAuth") public Usuario actualizar(@PathVariable Long id, @Valid @RequestBody Usuario d) { return service.actualizar(id, d); }
    @DeleteMapping("/{id}") @SecurityRequirement(name = "bearerAuth") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
