package sg.usuarios_service.dto;



import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
/**
 * Estructura de entrada de la API; sus anotaciones validan los campos antes de ejecutar el servicio.
 */

public record PerfilRequest(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 50) String apellidos,
        @Size(max = 20) String telefono,
        @NotBlank @Size(max = 150) String direccion,
        @NotBlank @Size(max = 80) String region,
        @NotBlank @Size(max = 80) String comuna,
        @NotNull LocalDate nacimiento) {}
