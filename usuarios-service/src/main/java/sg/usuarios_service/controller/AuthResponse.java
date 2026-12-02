package sg.usuarios_service.controller;

public record AuthResponse(String accessToken, String tokenType, long expiresIn, UsuarioPublico usuario) {}
