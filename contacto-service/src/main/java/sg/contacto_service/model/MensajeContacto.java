package sg.contacto_service.model;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import sg.contacto_service.model.EstadoContacto;
/**
 * Modelo de datos de contacto que JPA relaciona con las tablas de PostgreSQL.
 */
@Entity public class MensajeContacto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank private String nombre;
    @Email private String correo;
    @NotBlank private String asunto;
    @NotBlank @Column(length = 3000) private String mensaje;
    @Enumerated(EnumType.STRING) private EstadoContacto estado = EstadoContacto.NUEVO;
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    public MensajeContacto() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; } public void setNombre(String v) { nombre = v; }
    public String getCorreo() { return correo; } public void setCorreo(String v) { correo = v; }
    public String getAsunto() { return asunto; } public void setAsunto(String v) { asunto = v; }
    public String getMensaje() { return mensaje; } public void setMensaje(String v) { mensaje = v; }
    public EstadoContacto getEstado() { return estado; } public void setEstado(EstadoContacto v) { estado = v; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; } public void setFechaCreacion(LocalDateTime v) { fechaCreacion = v; }
}
