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
@Service public class MensajeContactoService {
    private final MensajeContactoRepository repository;
    public MensajeContactoService(MensajeContactoRepository repository) { this.repository = repository; }
    public List<MensajeContacto> listar() { return repository.findAll(); }
    public MensajeContacto obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id)); }
    public MensajeContacto crear(MensajeContacto x) {
        if (x == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        return repository.save(x);
    }
    public MensajeContacto actualizar(Long id, MensajeContacto d) {
        MensajeContacto x = obtener(id);
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (d.getNombre() != null && !d.getNombre().isBlank()) x.setNombre(d.getNombre());
        if (d.getCorreo() != null && !d.getCorreo().isBlank()) x.setCorreo(d.getCorreo());
        if (d.getAsunto() != null && !d.getAsunto().isBlank()) x.setAsunto(d.getAsunto());
        if (d.getMensaje() != null && !d.getMensaje().isBlank()) x.setMensaje(d.getMensaje()); if (d.getEstado() != null) x.setEstado(d.getEstado());
        return repository.save(x);
    }
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
}
