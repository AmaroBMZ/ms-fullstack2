package sg.productos_service.config;



import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import sg.productos_service.model.Producto;
import sg.productos_service.repository.ProductoRepository;
/**
 * Carga los datos iniciales requeridos por productos sin duplicarlos en reinicios.
 */

@Component
public class DataInitializer implements CommandLineRunner {
    private final ProductoRepository repository;

    public DataInitializer(ProductoRepository repository) {
        this.repository = repository;
    }
    // Crea los datos iniciales que falten para que la aplicación pueda usarse al iniciar.

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        repository.saveAll(List.of(
            producto("101", "Control inalámbrico", "Accesorios", "Control para videojuegos con conexión inalámbrica.", 54990, 12, "/imagenes/control.jpg"),
            producto("102", "Consola clásica", "Consolas", "Consola para disfrutar videojuegos en casa.", 129990, 8, "/imagenes/consola.jpg"),
            producto("103", "Audífonos", "Accesorios", "Audífonos para jugar con comodidad.", 44990, 15, "/imagenes/audifonos.jpg"),
            producto("104", "Teclado compacto", "Accesorios", "Teclado compacto retroiluminado.", 64990, 10, "/imagenes/teclado.jpg"),
            producto("105", "Mouse de escritorio", "Accesorios", "Mouse para navegar y jugar.", 29990, 20, "/imagenes/mouse.jpg"),
            producto("106", "Consola portátil", "Consolas", "Consola portátil con controles integrados.", 299990, 5, "/imagenes/portatil.jpg"),
            producto("107", "Videojuegos", "Videojuegos", "Selección de videojuegos de demostración.", 39990, 18, "/imagenes/juegos.jpg"),
            producto("108", "Monitor para jugar", "Accesorios", "Monitor para completar el espacio de juego.", 189990, 3, "/imagenes/setup.jpg")
        ));
    }

    private Producto producto(String codigo, String nombre, String categoria, String descripcion,
                              int precio, int stock, String imagen) {
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setCategoria(categoria);
        producto.setDescripcion(descripcion);
        producto.setPrecio(BigDecimal.valueOf(precio));
        producto.setStock(stock);
        producto.setCritico(Math.min(3, Math.max(1, stock / 3)));
        producto.setUrlImagen(imagen);
        producto.setAltImagen(nombre);
        return producto;
    }
}
