package sg.ordenes_service.controller;


import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import sg.ordenes_service.model.Encomienda;
import sg.ordenes_service.service.EncomiendaService;
/**
 * Expone los endpoints REST de ordenes, valida las solicitudes y delega las reglas al servicio.
 */
@RestController @RequestMapping({"/api/v1/encomiendas", "/api/v1/encomienda"}) @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class EncomiendaController {
    private final EncomiendaService service;
    public EncomiendaController(EncomiendaService service) { this.service = service; }
    // Consulta todos los registros disponibles en el repositorio.
    @GetMapping public List<Encomienda> listar() { return service.listar(); }
    @GetMapping("/mias") public List<Encomienda> misPedidos(@AuthenticationPrincipal String correo) { return service.porCorreoCliente(correo); }

    @GetMapping("/seguimiento/{codigo}") public Encomienda seguimiento(@PathVariable String codigo) { return service.porCodigo(codigo); }
    // Busca un registro por identificador y responde con 404 cuando no existe.
    @GetMapping("/id/{id}") public Encomienda obtener(@PathVariable Long id) { return service.obtener(id); }
    @PutMapping("/seguimiento/{codigo}") public Encomienda actualizarSeguimiento(@PathVariable String codigo, @RequestBody Encomienda d) { return service.actualizarPorCodigo(codigo, d); }
    @GetMapping("/codigo/{codigo}") public Encomienda buscarCodigo(@PathVariable String codigo) { return service.porCodigo(codigo); }
    @GetMapping("/{codigo:[A-Za-z0-9-]+}") public Encomienda consultarCodigo(@PathVariable String codigo) { return service.porCodigo(codigo); }
    @PutMapping("/{codigo:[A-Za-z0-9-]+}") public Encomienda actualizarCodigo(@PathVariable String codigo, @RequestBody Encomienda d) { return service.actualizarPorCodigo(codigo, d); }

    // Valida el cuerpo recibido y guarda un registro nuevo en PostgreSQL.
    @PostMapping public Encomienda crear(@AuthenticationPrincipal String correo, @Valid @RequestBody Encomienda x) { if (correo != null) x.setCorreoCliente(correo); return service.crear(x); }
    // Busca el registro y aplica únicamente los campos entregados antes de guardarlo.
    @PutMapping("/id/{id}") public Encomienda actualizar(@PathVariable Long id, @RequestBody Encomienda d) { return service.actualizar(id, d); }
    // Comprueba que el registro exista y luego lo elimina del repositorio.
    @DeleteMapping("/id/{id}") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
