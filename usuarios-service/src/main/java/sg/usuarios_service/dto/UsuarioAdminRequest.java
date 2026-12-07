package sg.usuarios_service.dto;



import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
/**
 * Estructura de entrada de la API; sus anotaciones validan los campos antes de ejecutar el servicio.
 */

public record UsuarioAdminRequest(
        @NotBlank @Size(max = 12) String run,
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 50) String apellidos,
        @NotBlank @Email @Size(max = 100) String correo,
        @Size(min = 12, max = 72) String clave,
        @Size(max = 20) String telefono,
        @NotBlank @Size(max = 150) String direccion,
        @NotBlank @Size(max = 80) String region,
        @NotBlank @Size(max = 80) String comuna,
        LocalDate nacimiento,
        @NotNull Boolean activo,
        @NotBlank String rol) {}
