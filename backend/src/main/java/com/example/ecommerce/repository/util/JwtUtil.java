package com.example.ecommerce.repository.util;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import com.example.ecommerce.entity.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration}") private Long expiration;

    private SecretKey getKey() { return Keys.hmacShaKeyFor(secret.getBytes()); }

    public String generateToken(Long userId, String username, Role role) {
        return Jwts.builder().setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role.name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey()).compact();
    }

    public TokenIdentity parseToken(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(getKey()).build()
                .parseClaimsJws(token).getBody();
        String roleValue = claims.get("role", String.class);
        Role role = roleValue == null ? Role.CUSTOMER : Role.valueOf(roleValue);
        return new TokenIdentity(
                Long.valueOf(claims.getSubject()),
                claims.get("username", String.class),
                role
        );
    }

    public record TokenIdentity(Long userId, String username, Role role) {
    }
}
