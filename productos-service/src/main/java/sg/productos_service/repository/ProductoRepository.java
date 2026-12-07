package sg.productos_service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import sg.productos_service.model.Producto;
import java.util.Optional;
/**
 * Acceso a PostgreSQL para productos; Spring Data implementa las consultas derivadas de esta interfaz.
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // Spring Data genera esta consulta a partir del nombre del método.
    Optional<Producto> findByCodigo(String codigo);
    // Spring Data genera esta consulta a partir del nombre del método.
    boolean existsByCodigo(String codigo);
}
