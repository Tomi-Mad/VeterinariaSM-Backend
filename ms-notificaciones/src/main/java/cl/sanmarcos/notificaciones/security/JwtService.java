package cl.sanmarcos.notificaciones.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Valida los tokens que emite ms-usuarios (mismo secreto compartido).
 * Además, para el proceso programado (que corre sin ningún usuario conectado) emite un token interno
 * de vida corta con rol ADMINISTRADOR, para poder consultar a ms-citas y ms-pacientes.
 */
@Service
public class JwtService {

    private final SecretKey key;

    public JwtService(@Value("${app.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims leer(String token) throws JwtException {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    /** Token interno de 5 minutos para el proceso programado. */
    public String emitirTokenDeServicio() {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject("ms-notificaciones@sistema.interno")
                .claim("uid", 0)
                .claim("rol", "ADMINISTRADOR")
                .claim("tipo", "access")
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + 5 * 60 * 1000L))
                .signWith(key)
                .compact();
    }
}
