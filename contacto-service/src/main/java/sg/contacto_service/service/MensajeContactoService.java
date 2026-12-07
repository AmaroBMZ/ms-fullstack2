package sg.contacto_service.service;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sg.contacto_service.model.MensajeContacto;
import sg.contacto_service.model.EstadoContacto;

import sg.contacto_service.repository.MensajeContactoRepository;
import java.util.UUID;
import java.time.LocalDateTime;
/**
 * Aplica las reglas de negocio de contacto y coordina la lectura y escritura por el repositorio.
 */
@Service public class MensajeContactoService {
    private final MensajeContactoRepository repository;
    public MensajeContactoService(MensajeContactoRepository repository) { this.repository = repository; }
    // Consulta todos los registros disponibles en el repositorio.
    public List<MensajeContacto> listar() { return repository.findAll(); }
    // Busca un registro por identificador y responde con 404 cuando no existe.
    public MensajeContacto obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id)); }
    // Valida el cuerpo recibido y guarda un registro nuevo en PostgreSQL.
    public MensajeContacto crear(MensajeContacto x) {
        if (x == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        return repository.save(x);
    }
    // Busca el registro y aplica únicamente los campos entregados antes de guardarlo.
    public MensajeContacto actualizar(Long id, MensajeContacto d) {
        MensajeContacto x = obtener(id);
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (d.getNombre() != null && !d.getNombre().isBlank()) x.setNombre(d.getNombre());
        if (d.getCorreo() != null && !d.getCorreo().isBlank()) x.setCorreo(d.getCorreo());
        if (d.getAsunto() != null && !d.getAsunto().isBlank()) x.setAsunto(d.getAsunto());
        if (d.getMensaje() != null && !d.getMensaje().isBlank()) x.setMensaje(d.getMensaje()); if (d.getEstado() != null) x.setEstado(d.getEstado());
        return repository.save(x);
    }
    // Comprueba que el registro exista y luego lo elimina del repositorio.
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
}
