package sg.usuarios_service.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
@Entity public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank private String nombre;
    @NotBlank @Email @Column(unique = true) private String correo;
    private String telefono;
    private String direccion;
    @JsonIgnore @Column(length = 100) private String claveHash;
    @Transient @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) private String clave;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private TipoUsuario tipo = TipoUsuario.CLIENTE;
    public Usuario() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; } public void setNombre(String v) { nombre = v; }
    public String getCorreo() { return correo; } public void setCorreo(String v) { correo = v; }
    public String getTelefono() { return telefono; } public void setTelefono(String v) { telefono = v; }
    public String getDireccion() { return direccion; } public void setDireccion(String v) { direccion = v; }
    public String getClaveHash() { return claveHash; } public void setClaveHash(String v) { claveHash = v; }
    public String getClave() { return clave; } public void setClave(String v) { clave = v; }
    public TipoUsuario getTipo() { return tipo; } public void setTipo(TipoUsuario v) { tipo = v; }
}
