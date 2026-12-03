package sg.usuarios_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioCredencialesRequest(
        @NotBlank String actual,
        @NotBlank @Email String correo,
        @Size(min = 12, max = 72) String nueva) {}
