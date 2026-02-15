package com.dimas.concert_ticketing.security;

import com.dimas.concert_ticketing.enums.UserRole;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final AppSecurityProperties props;
    private final Key key;

    public JwtService(AppSecurityProperties props) {
        this.props = props;

        // NOTE: pastiin secret >= 32 chars (HS256)
        this.key = Keys.hmacShaKeyFor(props.getJwtSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String subjectEmail, UserRole role, long minutes) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(minutes * 60);

        return Jwts.builder()
                .setSubject(subjectEmail)
                .claim("role", role.name())
                .claim("typ", "access")
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(String subjectEmail, long days) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(days * 24L * 60L * 60L);

        return Jwts.builder()
                .setSubject(subjectEmail)
                .claim("typ", "refresh")
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /** Parse & validate signature + exp */
    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

    public String getSubject(String token) {
        return parse(token).getBody().getSubject();
    }

    public String getRole(String token) {
        Object role = parse(token).getBody().get("role");
        return role == null ? null : role.toString();
    }

    public String getType(String token) {
        Object typ = parse(token).getBody().get("typ");
        return typ == null ? null : typ.toString();
    }
}
