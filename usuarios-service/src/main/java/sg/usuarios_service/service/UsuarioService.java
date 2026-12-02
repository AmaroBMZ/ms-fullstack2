package sg.usuarios_service.service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sg.usuarios_service.model.Usuario;

import sg.usuarios_service.repository.UsuarioRepository;
import java.util.UUID;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
@Service public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) { this.repository = repository; this.passwordEncoder = passwordEncoder; }
    public List<Usuario> listar() { return repository.findAll(); }
    public Usuario obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id)); }
    public Usuario crear(Usuario x) {
        if (x == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (x.getClave() != null && !x.getClave().isBlank()) x.setClaveHash(passwordEncoder.encode(x.getClave()));
        return repository.save(x);
    }
    public Usuario actualizar(Long id, Usuario d) {
        Usuario x = obtener(id);
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (d.getNombre() != null && !d.getNombre().isBlank()) x.setNombre(d.getNombre());
        if (d.getCorreo() != null && !d.getCorreo().isBlank()) x.setCorreo(d.getCorreo());
        if (d.getTelefono() != null) x.setTelefono(d.getTelefono()); if (d.getDireccion() != null) x.setDireccion(d.getDireccion());
        if (d.getTipo() != null) x.setTipo(d.getTipo());
        if (d.getClave() != null && !d.getClave().isBlank()) x.setClaveHash(passwordEncoder.encode(d.getClave()));
        return repository.save(x);
    }
    public Usuario autenticar(String correo, String clave) {
        Usuario x = repository.findByCorreoIgnoreCase(correo).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        if (x.getClaveHash() == null || !passwordEncoder.matches(clave, x.getClaveHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        return x;
    }
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
}
