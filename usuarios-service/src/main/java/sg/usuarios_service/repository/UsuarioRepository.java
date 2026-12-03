package sg.usuarios_service.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import sg.usuarios_service.model.Usuario;
import java.util.Optional;
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByRunIgnoreCase(String run);
}
