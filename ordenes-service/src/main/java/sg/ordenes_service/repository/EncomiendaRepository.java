package sg.ordenes_service.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import sg.ordenes_service.model.Encomienda;
import java.util.Optional;
public interface EncomiendaRepository extends JpaRepository<Encomienda, Long> {
    java.util.List<Encomienda> findByCorreoClienteIgnoreCaseOrderByFechaCreacionDesc(String correoCliente);
    Optional<Encomienda> findByCodigoSeguimiento(String codigoSeguimiento);
    boolean existsByCodigoSeguimiento(String codigoSeguimiento);
}
