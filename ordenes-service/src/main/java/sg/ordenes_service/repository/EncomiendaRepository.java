package sg.ordenes_service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import sg.ordenes_service.model.Encomienda;
import java.util.Optional;
/**
 * Acceso a PostgreSQL para ordenes; Spring Data implementa las consultas derivadas de esta interfaz.
 */
public interface EncomiendaRepository extends JpaRepository<Encomienda, Long> {
    java.util.List<Encomienda> findByCorreoClienteIgnoreCaseOrderByFechaCreacionDesc(String correoCliente);
    // Spring Data genera esta consulta a partir del nombre del método.
    Optional<Encomienda> findByCodigoSeguimiento(String codigoSeguimiento);
    // Spring Data genera esta consulta a partir del nombre del método.
    boolean existsByCodigoSeguimiento(String codigoSeguimiento);
}
