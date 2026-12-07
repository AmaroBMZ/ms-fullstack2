package sg.usuarios_service.controller;


import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.usuarios_service.service.UsuarioService;
import sg.usuarios_service.service.AuthService;
import sg.usuarios_service.dto.UsuarioAdminRequest;
import sg.usuarios_service.dto.UsuarioDto;
/**
 * Expone los endpoints REST de usuarios, valida las solicitudes y delega las reglas al servicio.
 */
@RestController @RequestMapping("/api/v1/usuarios") @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class UsuarioController {
    private final UsuarioService service;
    private final AuthService authService;
    public UsuarioController(UsuarioService service, AuthService authService) { this.service = service; this.authService = authService; }
    // Consulta todos los registros disponibles en el repositorio.
    @GetMapping public List<UsuarioDto> listar() { return authService.listarUsuarios(); }
    // Busca un registro por identificador y responde con 404 cuando no existe.
    @GetMapping("/{id}") public UsuarioDto obtener(@PathVariable Long id) { return authService.obtenerUsuarioAdmin(id); }

    // Valida el cuerpo recibido y guarda un registro nuevo en PostgreSQL.
    @PostMapping public UsuarioDto crear(@Valid @RequestBody UsuarioAdminRequest x) { return authService.crearUsuarioAdmin(x); }
    // Busca el registro y aplica únicamente los campos entregados antes de guardarlo.
    @PutMapping("/{id}") public UsuarioDto actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioAdminRequest d) { return authService.actualizarUsuarioAdmin(id, d); }
    // Comprueba que el registro exista y luego lo elimina del repositorio.
    @DeleteMapping("/{id}") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
