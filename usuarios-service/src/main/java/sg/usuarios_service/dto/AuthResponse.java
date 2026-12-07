package sg.usuarios_service.dto;
/**
 * Estructura de salida de la API para entregar datos al frontend sin exponer entidades internas.
 */



public record AuthResponse(String token, String tipoToken, UsuarioDto usuario) {}
