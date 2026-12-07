package sg.usuarios_service.dto;



import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
/**
 * Estructura de entrada de la API; sus anotaciones validan los campos antes de ejecutar el servicio.
 */

public record CambioCredencialesRequest(
        @NotBlank String actual,
        @NotBlank @Email String correo,
        @Size(min = 12, max = 72) String nueva) {}
