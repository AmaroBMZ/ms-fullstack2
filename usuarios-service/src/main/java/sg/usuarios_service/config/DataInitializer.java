package sg.usuarios_service.config;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import sg.usuarios_service.model.Rol;
import sg.usuarios_service.model.Usuario;
import sg.usuarios_service.repository.RolRepository;
import sg.usuarios_service.repository.UsuarioRepository;
/**
 * Carga los datos iniciales requeridos por usuarios sin duplicarlos en reinicios.
 */

@Component
public class DataInitializer implements CommandLineRunner {
    private final RolRepository roles;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    @Value("${app.seed.admin.email}") private String adminEmail;
    @Value("${app.seed.admin.password}") private String adminPassword;
    @Value("${app.seed.seller.email}") private String sellerEmail;
    @Value("${app.seed.seller.password}") private String sellerPassword;

    public DataInitializer(RolRepository roles, UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.roles = roles;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }
    // Crea los datos iniciales que falten para que la aplicación pueda usarse al iniciar.

    @Override
    @Transactional
    public void run(String... args) {
        crearRolSiFalta("ROLE_ADMIN");
        crearRolSiFalta("ROLE_VENDEDOR");
        crearRolSiFalta("ROLE_CLIENTE");
        crearUsuarioInicial(adminEmail, adminPassword, "11111111-1", "Administrador", "Inicial", "ROLE_ADMIN");
        crearUsuarioInicial(sellerEmail, sellerPassword, "22222222-2", "Vendedor", "Inicial", "ROLE_VENDEDOR");
    }

    private Rol crearRolSiFalta(String nombre) {
        return roles.findByNombre(nombre).orElseGet(() -> roles.save(new Rol(nombre)));
    }

    private void crearUsuarioInicial(String correo, String clave, String run, String nombre,
                                     String apellidos, String rolNombre) {
        if (clave == null || clave.isBlank() || usuarios.existsByCorreoIgnoreCase(correo)) return;
        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo.trim().toLowerCase());
        usuario.setPassword(passwordEncoder.encode(clave));
        usuario.setDireccion("Santiago");
        usuario.setRegion("Metropolitana de Santiago");
        usuario.setComuna("Santiago");
        usuario.getRoles().add(crearRolSiFalta(rolNombre));
        usuarios.save(usuario);
    }
}
