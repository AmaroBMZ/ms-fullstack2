package sg.ordenes_service.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.ordenes_service.model.Encomienda;
import sg.ordenes_service.service.EncomiendaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
@RestController @RequestMapping({"/api/v1/encomiendas", "/api/v1/encomienda"}) @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class EncomiendaController {
    private final EncomiendaService service;
    public EncomiendaController(EncomiendaService service) { this.service = service; }
    @GetMapping @SecurityRequirement(name = "bearerAuth") public List<Encomienda> listar() { return service.listar(); }

    @GetMapping("/seguimiento/{codigo}") @SecurityRequirement(name = "bearerAuth") public Encomienda seguimiento(@PathVariable String codigo) { return service.porCodigo(codigo); }
    @GetMapping("/id/{id}") @SecurityRequirement(name = "bearerAuth") public Encomienda obtener(@PathVariable Long id) { return service.obtener(id); }
    @PutMapping("/seguimiento/{codigo}") @SecurityRequirement(name = "bearerAuth") public Encomienda actualizarSeguimiento(@PathVariable String codigo, @RequestBody Encomienda d) { return service.actualizarPorCodigo(codigo, d); }
    @GetMapping("/codigo/{codigo}") @SecurityRequirement(name = "bearerAuth") public Encomienda buscarCodigo(@PathVariable String codigo) { return service.porCodigo(codigo); }
    @GetMapping("/{codigo:[A-Za-z0-9-]+}") @SecurityRequirement(name = "bearerAuth") public Encomienda consultarCodigo(@PathVariable String codigo) { return service.porCodigo(codigo); }
    @PutMapping("/{codigo:[A-Za-z0-9-]+}") @SecurityRequirement(name = "bearerAuth") public Encomienda actualizarCodigo(@PathVariable String codigo, @RequestBody Encomienda d) { return service.actualizarPorCodigo(codigo, d); }

    @PostMapping @SecurityRequirement(name = "bearerAuth") public Encomienda crear(@Valid @RequestBody Encomienda x) { return service.crear(x); }
    @PutMapping("/id/{id}") @SecurityRequirement(name = "bearerAuth") public Encomienda actualizar(@PathVariable Long id, @RequestBody Encomienda d) { return service.actualizar(id, d); }
    @DeleteMapping("/id/{id}") @SecurityRequirement(name = "bearerAuth") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
