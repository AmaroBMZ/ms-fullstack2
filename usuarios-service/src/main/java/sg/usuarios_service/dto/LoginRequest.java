package sg.usuarios_service.dto;



import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
/**
 * Estructura de entrada de la API; sus anotaciones validan los campos antes de ejecutar el servicio.
 */

public record LoginRequest(@NotBlank @Email String correo, @NotBlank String password) {}
