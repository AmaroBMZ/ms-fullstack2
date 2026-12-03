package sg.productos_service.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import sg.productos_service.model.Producto;
import java.util.Optional;
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}
