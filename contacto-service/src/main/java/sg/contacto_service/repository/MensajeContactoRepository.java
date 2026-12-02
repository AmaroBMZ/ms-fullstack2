package sg.contacto_service.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import sg.contacto_service.model.MensajeContacto;
import java.util.Optional;
public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {
}
