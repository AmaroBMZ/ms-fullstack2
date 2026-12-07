package sg.productos_service.controller;


import java.util.List;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sg.productos_service.model.Producto;
import sg.productos_service.service.ProductoService;
/**
 * Expone los endpoints REST de productos, valida las solicitudes y delega las reglas al servicio.
 */
@RestController @RequestMapping({"/api/v1/productos", "/api/productos"}) @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ProductoController {
    private final ProductoService service;
    public ProductoController(ProductoService service) { this.service = service; }
    // Consulta todos los registros disponibles en el repositorio.
    @GetMapping public List<Producto> listar() { return service.listar(); }
    // Busca un registro por identificador y responde con 404 cuando no existe.
    @GetMapping("/{codigo}") public Producto obtener(@PathVariable String codigo) { return service.porCodigo(codigo); }

    // Valida el cuerpo recibido y guarda un registro nuevo en PostgreSQL.
    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')") public Producto crear(@Valid @RequestBody Producto x) { return service.crear(x); }
    // Busca el registro y aplica únicamente los campos entregados antes de guardarlo.
    @PutMapping("/{codigo}") @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')") public Producto actualizar(@PathVariable String codigo, @Valid @RequestBody Producto d) { return service.actualizarPorCodigo(codigo, d); }
    // Comprueba que el registro exista y luego lo elimina del repositorio.
    @DeleteMapping("/{codigo}") @PreAuthorize("hasRole('ADMIN')") public void eliminar(@PathVariable String codigo) { service.eliminarPorCodigo(codigo); }
}
