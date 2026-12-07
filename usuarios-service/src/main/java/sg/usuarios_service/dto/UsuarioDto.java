package sg.usuarios_service.dto;



import java.time.LocalDate;
/**
 * Estructura de salida de la API para entregar datos al frontend sin exponer entidades internas.
 */

public record UsuarioDto(Long id, String run, String nombre, String apellidos, String correo,
        String telefono, String direccion, String region, String comuna, LocalDate nacimiento,
        boolean activo, String rol) {}
