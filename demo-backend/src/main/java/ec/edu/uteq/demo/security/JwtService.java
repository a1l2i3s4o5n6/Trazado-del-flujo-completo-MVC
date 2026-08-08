package ec.edu.uteq.demo.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey key;
	private final long expirationMillis;

	public JwtService(@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration-ms:86400000}") long expirationMillis) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMillis = expirationMillis;
	}

	public String generarToken(String username) {
		Date now = new Date();
		Date expiracion = new Date(now.getTime() + expirationMillis);
		return Jwts.builder()
				.subject(username)
				.issuedAt(now)
				.expiration(expiracion)
				.signWith(key)
				.compact();
	}

	public String extraerUsuario(String token) {
		return parseClaims(token).getSubject();
	}

	public boolean esValido(String token) {
		try {
			parseClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	private Claims parseClaims(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
}
