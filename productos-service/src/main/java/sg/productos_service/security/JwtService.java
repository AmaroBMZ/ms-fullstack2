package sg.productos_service.security;



import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
/**
 * Aplica las reglas de negocio de productos y coordina la lectura y escritura por el repositorio.
 */

@Service
public class JwtService {
    // Convierte el secreto configurado en la clave HMAC usada para firmar y validar JWT.
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration:86400000}") private long expiration;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
    // Emite un JWT con correo, roles y fechas de emisión y expiración.

    public String generar(String correo, List<String> roles) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(correo)
                .claim("roles", roles)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiration))
                .signWith(key())
                .compact();
    }
    // Verifica la firma y vigencia del JWT y devuelve sus datos.

    public Claims validar(String token) {
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
    }
}
