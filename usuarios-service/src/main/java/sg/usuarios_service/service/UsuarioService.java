package sg.usuarios_service.service;



import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sg.usuarios_service.repository.UsuarioRepository;
/**
 * Aplica las reglas de negocio de usuarios y coordina la lectura y escritura por el repositorio.
 */

@Service
public class UsuarioService {
    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) { this.repository = repository; }
    // Comprueba que el registro exista y luego lo elimina del repositorio.

    public void eliminar(Long id) {
        if (!repository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        repository.deleteById(id);
    }
}
