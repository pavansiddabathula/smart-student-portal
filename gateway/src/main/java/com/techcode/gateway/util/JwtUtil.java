package com.techcode.gateway.util;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    // optional: token TTL if you want to generate tokens at gateway (usually backend does it)
    @Value("${jwt.ttl-ms:3600000}")
    private long ttlMs;

    private Key key() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Parse and return claims. Throws JwtException / ExpiredJwtException on invalid/expired tokens.
     */
    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                   .setSigningKey(key())
                   .build()
                   .parseClaimsJws(token)
                   .getBody();
    }

    public boolean validateToken(String token) {
        try {
            Claims c = parseClaims(token);
            // optionally check audience/issuer here
            return c != null && (c.getExpiration() == null || c.getExpiration().after(new Date()));
        } catch (ExpiredJwtException ex) {
            throw ex;
        } catch (JwtException ex) {
            throw ex;
        }
    }

    public String getUsername(String token) {
        Claims c = parseClaims(token);
        return c.getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        Claims c = parseClaims(token);
        Object roles = c.get("role"); // might be string or list depending on how token was created
        if (roles == null) return List.of();
        if (roles instanceof String) {
            return List.of((String) roles);
        }
        if (roles instanceof List) {
            return (List<String>) roles;
        }
        return List.of(Objects.toString(roles));
    }

    public Long getUserId(String token) {
        Claims c = parseClaims(token);
        Object id = c.get("userId");
        if (id == null) return null;
        if (id instanceof Number) return ((Number) id).longValue();
        try {
            return Long.valueOf(String.valueOf(id));
        } catch (Exception e) {
            return null;
        }
    }

    /** Optional helper to create tokens if you later want the gateway to create tokens (usually done by auth-service) */
    public String createToken(String username, List<String> roles, Long userId) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + ttlMs);
        Claims claims = Jwts.claims().setSubject(username);
        claims.put("role", roles);
        claims.put("userId", userId);
        return Jwts.builder()
                   .setClaims(claims)
                   .setIssuedAt(now)
                   .setExpiration(exp)
                   .signWith(key())
                   .compact();
    }
}
