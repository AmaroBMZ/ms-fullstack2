package sg.ordenes_service.model;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import sg.ordenes_service.model.EstadoEncomienda;
/**
 * Modelo de datos de ordenes que JPA relaciona con las tablas de PostgreSQL.
 */
@Entity public class Encomienda {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String codigoSeguimiento;
    @NotBlank private String nombreCliente;
    @NotBlank @Email private String correoCliente;
    @NotBlank private String direccionEnvio;
    @NotBlank @Column(length = 5000) private String detallePedido;
    @NotNull @PositiveOrZero private BigDecimal total;
    @Enumerated(EnumType.STRING) private EstadoEncomienda estado = EstadoEncomienda.EN_RECEPCION;
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaActualizacion = LocalDateTime.now();
    public Encomienda() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getCodigoSeguimiento() { return codigoSeguimiento; } public void setCodigoSeguimiento(String v) { codigoSeguimiento = v; }
    public String getNombreCliente() { return nombreCliente; } public void setNombreCliente(String v) { nombreCliente = v; }
    public String getCorreoCliente() { return correoCliente; } public void setCorreoCliente(String v) { correoCliente = v; }
    public String getDireccionEnvio() { return direccionEnvio; } public void setDireccionEnvio(String v) { direccionEnvio = v; }
    public String getDetallePedido() { return detallePedido; } public void setDetallePedido(String v) { detallePedido = v; }
    public BigDecimal getTotal() { return total; } public void setTotal(BigDecimal v) { total = v; }
    public EstadoEncomienda getEstado() { return estado; } public void setEstado(EstadoEncomienda v) { estado = v; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; } public void setFechaCreacion(LocalDateTime v) { fechaCreacion = v; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; } public void setFechaActualizacion(LocalDateTime v) { fechaActualizacion = v; }
}
