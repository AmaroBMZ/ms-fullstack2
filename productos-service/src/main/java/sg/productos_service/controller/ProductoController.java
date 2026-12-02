package sg.productos_service.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import sg.productos_service.model.Producto;
import sg.productos_service.service.ProductoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
@RestController @RequestMapping({"/api/v1/productos", "/api/productos"}) @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ProductoController {
    private final ProductoService service;
    public ProductoController(ProductoService service) { this.service = service; }
    @GetMapping public List<Producto> listar() { return service.listar(); }
    @GetMapping("/{id}") public Producto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping @SecurityRequirement(name = "bearerAuth") public Producto crear(@Valid @RequestBody Producto x) { return service.crear(x); }
    @PutMapping("/{id}") @SecurityRequirement(name = "bearerAuth") public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto d) { return service.actualizar(id, d); }
    @DeleteMapping("/{id}") @SecurityRequirement(name = "bearerAuth") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
