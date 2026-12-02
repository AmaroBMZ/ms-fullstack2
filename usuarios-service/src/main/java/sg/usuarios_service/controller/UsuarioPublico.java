package sg.usuarios_service.controller;

import sg.usuarios_service.model.TipoUsuario;
import sg.usuarios_service.model.Usuario;

public record UsuarioPublico(Long id, String nombre, String correo, String telefono, String direccion, TipoUsuario tipo) {
    public static UsuarioPublico desde(Usuario u) {
        return new UsuarioPublico(u.getId(), u.getNombre(), u.getCorreo(), u.getTelefono(), u.getDireccion(), u.getTipo());
    }
}
