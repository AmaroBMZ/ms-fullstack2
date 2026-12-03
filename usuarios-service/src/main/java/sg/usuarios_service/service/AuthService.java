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

    @Transactional(readOnly = true)
    public AuthResponse iniciar(LoginRequest request) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(normalizar(request.correo()))
                .filter(Usuario::isActivo)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos."));
        return respuesta(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtenerPerfil(String correo) { return dto(buscar(correo)); }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listarUsuarios() { return usuarios.findAll().stream().map(this::dto).toList(); }

    @Transactional(readOnly = true)
    public UsuarioDto obtenerUsuarioAdmin(Long id) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        return dto(usuario);
    }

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

    private Usuario buscar(String correo) {
        return usuarios.findByCorreoIgnoreCase(normalizar(correo))
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }

    private Rol rol(String nombre) {
        return roles.findByNombre(nombre)
                .orElseThrow(() -> new IllegalStateException("Falta el rol inicial " + nombre));
    }

    private String normalizar(String correo) { return correo.trim().toLowerCase(Locale.ROOT); }

    private void validarLongitudClave(String clave) {
        if (clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 12
                || clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener entre 12 y 72 bytes en UTF-8.");
    }

    private String rolValido(String nombre) {
        String normalizado = nombre.startsWith("ROLE_") ? nombre : "ROLE_" + nombre.toUpperCase(Locale.ROOT);
        if (!List.of("ROLE_ADMIN", "ROLE_VENDEDOR", "ROLE_CLIENTE").contains(normalizado))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol no está permitido.");
        return normalizado;
    }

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

    private AuthResponse respuesta(Usuario usuario) {
        List<String> nombresRoles = usuario.getRoles().stream().map(Rol::getNombre).sorted().toList();
        return new AuthResponse(jwtService.generar(usuario.getCorreo(), nombresRoles), "Bearer", dto(usuario));
    }

    private UsuarioDto dto(Usuario u) {
        String rol = u.getRoles().stream().map(Rol::getNombre).sorted().findFirst().orElse("ROLE_CLIENTE");
        return new UsuarioDto(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getTelefono(), u.getDireccion(), u.getRegion(), u.getComuna(), u.getNacimiento(),
                u.isActivo(), rol);
    }
}
