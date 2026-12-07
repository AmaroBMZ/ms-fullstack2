package sg.usuarios_service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import sg.usuarios_service.model.Usuario;
import java.util.Optional;
/**
 * Acceso a PostgreSQL para usuarios; Spring Data implementa las consultas derivadas de esta interfaz.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Spring Data genera esta consulta a partir del nombre del método.
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    // Spring Data genera esta consulta a partir del nombre del método.
    boolean existsByCorreoIgnoreCase(String correo);
    // Spring Data genera esta consulta a partir del nombre del método.
    boolean existsByRunIgnoreCase(String run);
}
