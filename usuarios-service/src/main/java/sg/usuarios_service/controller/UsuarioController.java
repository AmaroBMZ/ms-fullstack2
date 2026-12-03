package sg.usuarios_service.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.usuarios_service.service.UsuarioService;
import sg.usuarios_service.service.AuthService;
import sg.usuarios_service.dto.UsuarioAdminRequest;
import sg.usuarios_service.dto.UsuarioDto;
@RestController @RequestMapping("/api/v1/usuarios") @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class UsuarioController {
    private final UsuarioService service;
    private final AuthService authService;
    public UsuarioController(UsuarioService service, AuthService authService) { this.service = service; this.authService = authService; }
    @GetMapping public List<UsuarioDto> listar() { return authService.listarUsuarios(); }
    @GetMapping("/{id}") public UsuarioDto obtener(@PathVariable Long id) { return authService.obtenerUsuarioAdmin(id); }

    @PostMapping public UsuarioDto crear(@Valid @RequestBody UsuarioAdminRequest x) { return authService.crearUsuarioAdmin(x); }
    @PutMapping("/{id}") public UsuarioDto actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioAdminRequest d) { return authService.actualizarUsuarioAdmin(id, d); }
    @DeleteMapping("/{id}") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
