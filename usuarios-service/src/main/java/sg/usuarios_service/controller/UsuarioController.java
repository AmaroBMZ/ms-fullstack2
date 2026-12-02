package sg.usuarios_service.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.usuarios_service.model.Usuario;
import sg.usuarios_service.service.UsuarioService;
@RestController @RequestMapping("/api/v1/usuarios") @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class UsuarioController {
    private final UsuarioService service;
    public UsuarioController(UsuarioService service) { this.service = service; }
    @GetMapping public List<Usuario> listar() { return service.listar(); }
    @GetMapping("/{id}") public Usuario obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping public Usuario crear(@Valid @RequestBody Usuario x) { return service.crear(x); }
    @PostMapping("/login") public Usuario login(@Valid @RequestBody LoginRequest x) { return service.autenticar(x.correo(), x.clave()); }
    @PutMapping("/{id}") public Usuario actualizar(@PathVariable Long id, @Valid @RequestBody Usuario d) { return service.actualizar(id, d); }
    @DeleteMapping("/{id}") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
