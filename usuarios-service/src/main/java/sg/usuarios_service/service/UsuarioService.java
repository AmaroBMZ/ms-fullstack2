package sg.usuarios_service.service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sg.usuarios_service.model.Usuario;

import sg.usuarios_service.repository.UsuarioRepository;
import java.util.UUID;
import java.time.LocalDateTime;
@Service public class UsuarioService {
    private final UsuarioRepository repository;
    public UsuarioService(UsuarioRepository repository) { this.repository = repository; }
    public List<Usuario> listar() { return repository.findAll(); }
    public Usuario obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id)); }
    public Usuario crear(Usuario x) {
        if (x == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        return repository.save(x);
    }
    public Usuario actualizar(Long id, Usuario d) {
        Usuario x = obtener(id);
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (d.getNombre() != null && !d.getNombre().isBlank()) x.setNombre(d.getNombre());
        if (d.getCorreo() != null && !d.getCorreo().isBlank()) x.setCorreo(d.getCorreo());
        if (d.getTelefono() != null) x.setTelefono(d.getTelefono()); if (d.getDireccion() != null) x.setDireccion(d.getDireccion());
        return repository.save(x);
    }
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
}
