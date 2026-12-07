package sg.productos_service.service;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sg.productos_service.model.Producto;

import sg.productos_service.repository.ProductoRepository;
import java.time.LocalDateTime;
/**
 * Aplica las reglas de negocio de productos y coordina la lectura y escritura por el repositorio.
 */
@Service public class ProductoService {
    private final ProductoRepository repository;
    public ProductoService(ProductoRepository repository) { this.repository = repository; }
    // Consulta todos los registros disponibles en el repositorio.
    public List<Producto> listar() { return repository.findAll(); }
    // Busca un registro por identificador y responde con 404 cuando no existe.
    public Producto obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id)); }
    // Busca el registro usando su código de negocio.
    public Producto porCodigo(String codigo) { return repository.findByCodigo(codigo).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + codigo)); }
    // Valida el cuerpo recibido y guarda un registro nuevo en PostgreSQL.
    public Producto crear(Producto x) {
        if (x == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (x.getCodigo() == null || x.getCodigo().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código del producto es obligatorio.");
        x.setCodigo(x.getCodigo().trim());
        if (repository.existsByCodigo(x.getCodigo())) throw new ResponseStatusException(HttpStatus.CONFLICT, "El código ya existe.");
        return repository.save(x);
    }
    // Busca un producto por código y aplica los cambios recibidos.
    public Producto actualizarPorCodigo(String codigo, Producto d) {
        Producto x = porCodigo(codigo);
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (d.getNombre() != null && !d.getNombre().isBlank()) x.setNombre(d.getNombre());
        if (d.getCategoria() != null && !d.getCategoria().isBlank()) x.setCategoria(d.getCategoria());
        if (d.getDescripcion() != null) x.setDescripcion(d.getDescripcion());
        if (d.getPrecio() != null) x.setPrecio(d.getPrecio());
        if (d.getStock() != null) x.setStock(d.getStock());
        if (d.getUrlImagen() != null) x.setUrlImagen(d.getUrlImagen());
        if (d.getAltImagen() != null) x.setAltImagen(d.getAltImagen());
        return repository.save(x);
    }
    // Busca un producto por código y elimina el registro encontrado.
    public void eliminarPorCodigo(String codigo) { repository.delete(porCodigo(codigo)); }
    // Busca el registro y aplica únicamente los campos entregados antes de guardarlo.
    public Producto actualizar(Long id, Producto d) {
        Producto x = obtener(id);
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (d.getNombre() != null && !d.getNombre().isBlank()) x.setNombre(d.getNombre());
        if (d.getCategoria() != null && !d.getCategoria().isBlank()) x.setCategoria(d.getCategoria());
        if (d.getDescripcion() != null) x.setDescripcion(d.getDescripcion());
        if (d.getPrecio() != null) x.setPrecio(d.getPrecio()); if (d.getStock() != null) x.setStock(d.getStock()); if (d.getUrlImagen() != null) x.setUrlImagen(d.getUrlImagen());
        return repository.save(x);
    }
    // Comprueba que el registro exista y luego lo elimina del repositorio.
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
}
