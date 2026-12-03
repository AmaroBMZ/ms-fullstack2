package sg.productos_service.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sg.productos_service.model.Producto;
import sg.productos_service.service.ProductoService;
@RestController @RequestMapping({"/api/v1/productos", "/api/productos"}) @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ProductoController {
    private final ProductoService service;
    public ProductoController(ProductoService service) { this.service = service; }
    @GetMapping public List<Producto> listar() { return service.listar(); }
    @GetMapping("/{codigo}") public Producto obtener(@PathVariable String codigo) { return service.porCodigo(codigo); }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')") public Producto crear(@Valid @RequestBody Producto x) { return service.crear(x); }
    @PutMapping("/{codigo}") @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')") public Producto actualizar(@PathVariable String codigo, @Valid @RequestBody Producto d) { return service.actualizarPorCodigo(codigo, d); }
    @DeleteMapping("/{codigo}") @PreAuthorize("hasRole('ADMIN')") public void eliminar(@PathVariable String codigo) { service.eliminarPorCodigo(codigo); }
}
