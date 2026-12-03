package sg.ordenes_service.service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sg.ordenes_service.model.Encomienda;
import sg.ordenes_service.model.EstadoEncomienda;

import sg.ordenes_service.repository.EncomiendaRepository;
import java.util.UUID;
import java.time.LocalDateTime;
@Service public class EncomiendaService {
    private final EncomiendaRepository repository;
    public EncomiendaService(EncomiendaRepository repository) { this.repository = repository; }
    public List<Encomienda> listar() { return repository.findAll(); }
    public List<Encomienda> porCorreoCliente(String correo) { return repository.findByCorreoClienteIgnoreCaseOrderByFechaCreacionDesc(correo); }
    public Encomienda obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id)); }
    public Encomienda crear(Encomienda x) {
        if (x == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        String codigo;
        do { codigo = "DINO-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(); }
        while (repository.existsByCodigoSeguimiento(codigo));
        x.setCodigoSeguimiento(codigo);
        if (x.getEstado() == null) x.setEstado(EstadoEncomienda.EN_RECEPCION);
        x.setFechaCreacion(LocalDateTime.now()); x.setFechaActualizacion(LocalDateTime.now());
        return repository.save(x);
    }
    public Encomienda actualizar(Long id, Encomienda d) {
        Encomienda x = obtener(id);
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo es obligatorio");
        if (d.getNombreCliente() != null && !d.getNombreCliente().isBlank()) x.setNombreCliente(d.getNombreCliente());
        if (d.getCorreoCliente() != null && !d.getCorreoCliente().isBlank()) x.setCorreoCliente(d.getCorreoCliente());
        if (d.getDireccionEnvio() != null && !d.getDireccionEnvio().isBlank()) x.setDireccionEnvio(d.getDireccionEnvio());
        if (d.getDetallePedido() != null && !d.getDetallePedido().isBlank()) x.setDetallePedido(d.getDetallePedido());
        if (d.getTotal() != null) x.setTotal(d.getTotal()); if (d.getEstado() != null) x.setEstado(d.getEstado());
        x.setFechaActualizacion(LocalDateTime.now());
        return repository.save(x);
    }
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
    public Encomienda porCodigo(String codigo) { return repository.findByCodigoSeguimiento(codigo.toUpperCase()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una encomienda con ese código")); }
    public Encomienda actualizarPorCodigo(String codigo, Encomienda detalles) { return actualizar(porCodigo(codigo).getId(), detalles); }
}
