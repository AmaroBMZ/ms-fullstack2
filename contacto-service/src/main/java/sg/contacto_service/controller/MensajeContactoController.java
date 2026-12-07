package sg.contacto_service.controller;


import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.contacto_service.model.MensajeContacto;
import sg.contacto_service.service.MensajeContactoService;
/**
 * Expone los endpoints REST de contacto, valida las solicitudes y delega las reglas al servicio.
 */
@RestController @RequestMapping("/api/v1/mensajes") @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class MensajeContactoController {
    private final MensajeContactoService service;
    public MensajeContactoController(MensajeContactoService service) { this.service = service; }
    // Consulta todos los registros disponibles en el repositorio.
    @GetMapping public List<MensajeContacto> listar() { return service.listar(); }
    // Busca un registro por identificador y responde con 404 cuando no existe.
    @GetMapping("/{id}") public MensajeContacto obtener(@PathVariable Long id) { return service.obtener(id); }

    // Valida el cuerpo recibido y guarda un registro nuevo en PostgreSQL.
    @PostMapping public MensajeContacto crear(@Valid @RequestBody MensajeContacto x) { return service.crear(x); }
    // Busca el registro y aplica únicamente los campos entregados antes de guardarlo.
    @PutMapping("/{id}") public MensajeContacto actualizar(@PathVariable Long id, @Valid @RequestBody MensajeContacto d) { return service.actualizar(id, d); }
    // Comprueba que el registro exista y luego lo elimina del repositorio.
    @DeleteMapping("/{id}") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
