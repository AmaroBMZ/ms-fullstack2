package sg.usuarios_service.security;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import sg.usuarios_service.controller.AuthResponse;
import sg.usuarios_service.controller.UsuarioPublico;
import sg.usuarios_service.model.Usuario;

@Service
public class JwtTokenService {
    private static final Duration VIGENCIA = Duration.ofMinutes(30);
    private final JwtEncoder encoder;

    public JwtTokenService(JwtEncoder encoder) { this.encoder = encoder; }

    public AuthResponse emitir(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("sikosis-api")
            .issuedAt(ahora)
            .expiresAt(ahora.plus(VIGENCIA))
            .subject(usuario.getCorreo())
            .claim("roles", List.of(usuario.getTipo().name()))
            .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthResponse(token, "Bearer", VIGENCIA.toSeconds(), UsuarioPublico.desde(usuario));
    }
}
