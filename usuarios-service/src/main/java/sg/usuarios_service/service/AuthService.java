package sg.usuarios_service.service;



import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sg.usuarios_service.dto.AuthResponse;
import sg.usuarios_service.dto.CambioCredencialesRequest;
import sg.usuarios_service.dto.LoginRequest;
import sg.usuarios_service.dto.PerfilRequest;
import sg.usuarios_service.dto.RegisterRequest;
import sg.usuarios_service.dto.UsuarioDto;
import sg.usuarios_service.dto.UsuarioAdminRequest;
import sg.usuarios_service.model.Rol;
import sg.usuarios_service.model.Usuario;
import sg.usuarios_service.repository.RolRepository;
import sg.usuarios_service.repository.UsuarioRepository;
import sg.usuarios_service.security.JwtService;
/**
 * Aplica las reglas de negocio de usuarios y coordina la lectura y escritura por el repositorio.
 */

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios, RolRepository roles,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    // Normaliza los identificadores, valida duplicados, asigna el rol Cliente, cifra la clave y devuelve un JWT.

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        validarLongitudClave(request.password());
        String correo = normalizar(request.correo());
        String run = request.run().trim().toUpperCase(Locale.ROOT);
        if (usuarios.existsByCorreoIgnoreCase(correo))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado.");
        if (usuarios.existsByRunIgnoreCase(run))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese RUN ya está registrado.");

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setTelefono(request.telefono());
        usuario.setDireccion(request.direccion().trim());
        usuario.setRegion(request.region().trim());
        usuario.setComuna(request.comuna().trim());
        usuario.setNacimiento(request.nacimiento());
        usuario.getRoles().add(rol("ROLE_CLIENTE"));
        return respuesta(usuarios.save(usuario));
    }
    // Comprueba que la cuenta esté activa y que la contraseña coincida antes de emitir el JWT.

    @Transactional(readOnly = true)
    public AuthResponse iniciar(LoginRequest request) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(normalizar(request.correo()))
                .filter(Usuario::isActivo)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos."));
        return respuesta(usuario);
    }

    // Renueva el JWT mientras el token actual siga siendo válido.
    @Transactional(readOnly = true)
    public AuthResponse refrescar(String correo) {
        return respuesta(buscar(correo));
    }
    // Carga los datos del usuario autenticado y los transforma al DTO público.

    @Transactional(readOnly = true)
    public UsuarioDto obtenerPerfil(String correo) { return dto(buscar(correo)); }
    // Lista las cuentas y oculta los campos internos al convertirlas a DTO.

    @Transactional(readOnly = true)
    public List<UsuarioDto> listarUsuarios() { return usuarios.findAll().stream().map(this::dto).toList(); }
    // Busca una cuenta por identificador para la consulta administrativa.

    @Transactional(readOnly = true)
    public UsuarioDto obtenerUsuarioAdmin(Long id) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        return dto(usuario);
    }
    // Valida los datos, cifra la clave, asigna el rol permitido y persiste la cuenta.

    @Transactional
    public UsuarioDto crearUsuarioAdmin(UsuarioAdminRequest request) {
        String correo = normalizar(request.correo());
        String run = request.run().trim().toUpperCase(Locale.ROOT);
        if (usuarios.existsByCorreoIgnoreCase(correo) || usuarios.existsByRunIgnoreCase(run))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo o RUN ya está registrado.");
        if (request.clave() == null || request.clave().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña inicial es obligatoria.");
        validarLongitudClave(request.clave());
        Usuario usuario = new Usuario();
        copiarDatos(usuario, request);
        usuario.setRun(run);
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(request.clave()));
        usuario.getRoles().add(rol(rolValido(request.rol())));
        return dto(usuarios.save(usuario));
    }
    // Actualiza una cuenta, valida sus identificadores y cifra una clave nueva si se entregó.

    @Transactional
    public UsuarioDto actualizarUsuarioAdmin(Long id, UsuarioAdminRequest request) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        String correo = normalizar(request.correo());
        String run = request.run().trim().toUpperCase(Locale.ROOT);
        if (!correo.equalsIgnoreCase(usuario.getCorreo()) && usuarios.existsByCorreoIgnoreCase(correo))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado.");
        if (!run.equalsIgnoreCase(usuario.getRun()) && usuarios.existsByRunIgnoreCase(run))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese RUN ya está registrado.");
        copiarDatos(usuario, request);
        usuario.setRun(run);
        usuario.setCorreo(correo);
        if (request.clave() != null && !request.clave().isBlank()) {
            validarLongitudClave(request.clave());
            usuario.setPassword(passwordEncoder.encode(request.clave()));
        }
        usuario.getRoles().clear();
        usuario.getRoles().add(rol(rolValido(request.rol())));
        return dto(usuarios.save(usuario));
    }
    // Modifica los datos de perfil del usuario autenticado sin cambiar su rol.

    @Transactional
    public UsuarioDto actualizarPerfil(String correo, PerfilRequest request) {
        Usuario usuario = buscar(correo);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setTelefono(request.telefono());
        usuario.setDireccion(request.direccion().trim());
        usuario.setRegion(request.region().trim());
        usuario.setComuna(request.comuna().trim());
        usuario.setNacimiento(request.nacimiento());
        return dto(usuarios.save(usuario));
    }
    // Verifica la clave actual y actualiza correo o contraseña con las reglas definidas.

    @Transactional
    public AuthResponse actualizarCredenciales(String correoActual, CambioCredencialesRequest request) {
        Usuario usuario = buscar(correoActual);
        if (!passwordEncoder.matches(request.actual(), usuario.getPassword()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La contraseña actual no coincide.");
        String nuevoCorreo = normalizar(request.correo());
        if (!nuevoCorreo.equalsIgnoreCase(usuario.getCorreo()) && usuarios.existsByCorreoIgnoreCase(nuevoCorreo))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado.");
        usuario.setCorreo(nuevoCorreo);
        if (request.nueva() != null && !request.nueva().isBlank()) {
            validarLongitudClave(request.nueva());
            usuario.setPassword(passwordEncoder.encode(request.nueva()));
        }
        return respuesta(usuarios.save(usuario));
    }
    // Obtiene una cuenta activa usando el correo normalizado.

    private Usuario buscar(String correo) {
        return usuarios.findByCorreoIgnoreCase(normalizar(correo))
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }
    // Recupera el rol inicial desde PostgreSQL o informa si falta su carga inicial.

    private Rol rol(String nombre) {
        return roles.findByNombre(nombre)
                .orElseThrow(() -> new IllegalStateException("Falta el rol inicial " + nombre));
    }
    // Limpia el correo y lo pasa a minúsculas para comparar y persistir de forma consistente.

    private String normalizar(String correo) { return correo.trim().toLowerCase(Locale.ROOT); }
    // Aplica el límite de bytes UTF-8 aceptado por BCrypt.

    private void validarLongitudClave(String clave) {
        if (clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 12
                || clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener entre 12 y 72 bytes en UTF-8.");
    }
    // Normaliza el nombre del rol y limita la asignación a los perfiles permitidos.

    private String rolValido(String nombre) {
        String normalizado = nombre.startsWith("ROLE_") ? nombre : "ROLE_" + nombre.toUpperCase(Locale.ROOT);
        if (!List.of("ROLE_ADMIN", "ROLE_VENDEDOR", "ROLE_CLIENTE").contains(normalizado))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol no está permitido.");
        return normalizado;
    }
    // Copia los campos de la solicitud administrativa a la entidad Usuario.

    private void copiarDatos(Usuario usuario, UsuarioAdminRequest request) {
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setTelefono(request.telefono());
        usuario.setDireccion(request.direccion().trim());
        usuario.setRegion(request.region().trim());
        usuario.setComuna(request.comuna().trim());
        usuario.setNacimiento(request.nacimiento());
        usuario.setActivo(Boolean.TRUE.equals(request.activo()));
    }
    // Genera el token Bearer y arma la respuesta de autenticación sin exponer la contraseña.

    private AuthResponse respuesta(Usuario usuario) {
        List<String> nombresRoles = usuario.getRoles().stream().map(Rol::getNombre).sorted().toList();
        return new AuthResponse(jwtService.generar(usuario.getCorreo(), nombresRoles), "Bearer", dto(usuario));
    }
    // Convierte la entidad Usuario al formato de respuesta que puede recibir el frontend.

    private UsuarioDto dto(Usuario u) {
        String rol = u.getRoles().stream().map(Rol::getNombre).sorted().findFirst().orElse("ROLE_CLIENTE");
        return new UsuarioDto(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getTelefono(), u.getDireccion(), u.getRegion(), u.getComuna(), u.getNacimiento(),
                u.isActivo(), rol);
    }
}
