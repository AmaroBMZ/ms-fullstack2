package sg.usuarios_service.dto;

public record AuthResponse(String token, String tipoToken, UsuarioDto usuario) {}
