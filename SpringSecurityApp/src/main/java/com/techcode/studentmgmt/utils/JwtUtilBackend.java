package com.techcode.studentmgmt.utils;

import java.security.Key;
import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtilBackend {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.ttl-ms:3600000}")
    private long ttlMs;

    private Key key() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // ------------------------------
    // CREATE TOKEN
    // ------------------------------
    public String createToken(String username, String role, Long userId) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + ttlMs);
        return Jwts.builder()
                .setSubject(username)
                .addClaims(Map.of("role", role, "userId", userId))
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key())
                .compact();
    }

    // ------------------------------
    // PARSE TOKEN (VERY IMPORTANT)
    // ------------------------------
    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
