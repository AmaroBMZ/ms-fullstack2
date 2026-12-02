package sg.usuarios_service.service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sg.usuarios_service.model.Usuario;
import sg.usuarios_service.controller.ActualizarCuentaRequest;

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
    public Usuario actualizarCuenta(String correoActual, ActualizarCuentaRequest d) {
        Usuario x = repository.findByCorreoIgnoreCase(correoActual)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La cuenta ya no existe."));
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        boolean cambiarCorreo = d.correo() != null && !d.correo().isBlank() && !d.correo().equalsIgnoreCase(x.getCorreo());
        boolean cambiarClave = d.claveNueva() != null && !d.claveNueva().isBlank();
        if (cambiarCorreo || cambiarClave) {
            if (d.claveActual() == null || x.getClaveHash() == null || !passwordEncoder.matches(d.claveActual(), x.getClaveHash()))
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La contraseña actual no es correcta.");
        }
        if (cambiarCorreo && repository.findByCorreoIgnoreCase(d.correo()).filter(u -> !u.getId().equals(x.getId())).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo pertenece a otra cuenta.");
        if (d.nombre() != null && !d.nombre().isBlank()) x.setNombre(d.nombre().trim());
        if (d.correo() != null && !d.correo().isBlank()) x.setCorreo(d.correo().trim());
        if (d.telefono() != null) x.setTelefono(d.telefono());
        if (d.direccion() != null) x.setDireccion(d.direccion());
        if (cambiarClave) {
            if (d.claveNueva().length() < 4 || d.claveNueva().length() > 100)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La nueva contraseña debe tener entre 4 y 100 caracteres.");
            x.setClaveHash(passwordEncoder.encode(d.claveNueva()));
        }
        return repository.save(x);
    }
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
}
