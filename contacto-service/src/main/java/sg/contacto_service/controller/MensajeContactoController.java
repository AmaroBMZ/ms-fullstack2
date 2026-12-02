package sg.contacto_service.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.contacto_service.model.MensajeContacto;
import sg.contacto_service.service.MensajeContactoService;
@RestController @RequestMapping("/api/v1/mensajes") @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class MensajeContactoController {
    private final MensajeContactoService service;
    public MensajeContactoController(MensajeContactoService service) { this.service = service; }
    @GetMapping public List<MensajeContacto> listar() { return service.listar(); }
    @GetMapping("/{id}") public MensajeContacto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping public MensajeContacto crear(@Valid @RequestBody MensajeContacto x) { return service.crear(x); }
    @PutMapping("/{id}") public MensajeContacto actualizar(@PathVariable Long id, @Valid @RequestBody MensajeContacto d) { return service.actualizar(id, d); }
    @DeleteMapping("/{id}") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
