package sg.usuarios_service.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank private String nombre;
    @NotBlank @Email @Column(unique = true) private String correo;
    private String telefono;
    private String direccion;
    public Usuario() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; } public void setNombre(String v) { nombre = v; }
    public String getCorreo() { return correo; } public void setCorreo(String v) { correo = v; }
    public String getTelefono() { return telefono; } public void setTelefono(String v) { telefono = v; }
    public String getDireccion() { return direccion; } public void setDireccion(String v) { direccion = v; }
}
