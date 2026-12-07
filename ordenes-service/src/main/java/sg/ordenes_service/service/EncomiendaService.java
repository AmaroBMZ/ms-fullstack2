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
/**
 * Aplica las reglas de negocio de ordenes y coordina la lectura y escritura por el repositorio.
 */
@Service public class EncomiendaService {
    private final EncomiendaRepository repository;
    public EncomiendaService(EncomiendaRepository repository) { this.repository = repository; }
    // Consulta todos los registros disponibles en el repositorio.
    public List<Encomienda> listar() { return repository.findAll(); }
    // Consulta el historial asociado al correo del cliente.
    public List<Encomienda> porCorreoCliente(String correo) { return repository.findByCorreoClienteIgnoreCaseOrderByFechaCreacionDesc(correo); }
    // Busca un registro por identificador y responde con 404 cuando no existe.
    public Encomienda obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id)); }
    // Valida el cuerpo recibido y guarda un registro nuevo en PostgreSQL.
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
    // Busca el registro y aplica únicamente los campos entregados antes de guardarlo.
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
    // Comprueba que el registro exista y luego lo elimina del repositorio.
    public void eliminar(Long id) { if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: " + id); repository.deleteById(id); }
    // Busca el registro usando su código de negocio.
    public Encomienda porCodigo(String codigo) { return repository.findByCodigoSeguimiento(codigo.toUpperCase()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una encomienda con ese código")); }
    // Busca un producto por código y aplica los cambios recibidos.
    public Encomienda actualizarPorCodigo(String codigo, Encomienda detalles) { return actualizar(porCodigo(codigo).getId(), detalles); }
}
