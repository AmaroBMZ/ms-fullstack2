package sg.productos_service.model;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
/**
 * Modelo de datos de productos que JPA relaciona con las tablas de PostgreSQL.
 */
@Entity public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) @NotBlank private String codigo;
    @NotBlank private String nombre;
    @NotBlank private String categoria;
    @Column(length = 1000) private String descripcion;
    @NotNull @PositiveOrZero private BigDecimal precio;
    @NotNull @PositiveOrZero private Integer stock;
    @PositiveOrZero private Integer critico;
    private String urlImagen;
    private String altImagen;
    public Producto() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; } public void setCodigo(String v) { codigo = v; }
    public String getNombre() { return nombre; } public void setNombre(String v) { nombre = v; }
    public String getCategoria() { return categoria; } public void setCategoria(String v) { categoria = v; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String v) { descripcion = v; }
    public BigDecimal getPrecio() { return precio; } public void setPrecio(BigDecimal v) { precio = v; }
    public Integer getStock() { return stock; } public void setStock(Integer v) { stock = v; }
    public Integer getCritico() { return critico; } public void setCritico(Integer v) { critico = v; }
    public String getUrlImagen() { return urlImagen; } public void setUrlImagen(String v) { urlImagen = v; }
    public String getAltImagen() { return altImagen; } public void setAltImagen(String v) { altImagen = v; }
}
