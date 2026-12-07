package sg.contacto_service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import sg.contacto_service.model.MensajeContacto;
import java.util.Optional;
/**
 * Acceso a PostgreSQL para contacto; Spring Data implementa las consultas derivadas de esta interfaz.
 */
public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {
}
