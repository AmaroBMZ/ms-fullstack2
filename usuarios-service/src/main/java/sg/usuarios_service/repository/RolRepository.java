package sg.usuarios_service.repository;



import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import sg.usuarios_service.model.Rol;
/**
 * Acceso a PostgreSQL para usuarios; Spring Data implementa las consultas derivadas de esta interfaz.
 */

public interface RolRepository extends JpaRepository<Rol, Long> {
    // Spring Data genera esta consulta a partir del nombre del método.
    Optional<Rol> findByNombre(String nombre);
}
