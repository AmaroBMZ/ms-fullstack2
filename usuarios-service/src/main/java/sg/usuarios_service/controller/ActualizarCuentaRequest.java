package sg.usuarios_service.controller;

import jakarta.validation.constraints.Email;

public record ActualizarCuentaRequest(
    String nombre,
    @Email String correo,
    String telefono,
    String direccion,
    String claveActual,
    String claveNueva
) {}
