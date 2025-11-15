package com.techcode.gateway.security;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.techcode.gateway.util.JwtUtil;

import io.jsonwebtoken.ExpiredJwtException;
import reactor.core.publisher.Mono;

@Component
public class JwtReactiveAuthenticationManager implements ReactiveAuthenticationManager {

    private final JwtUtil jwtUtil;

    public JwtReactiveAuthenticationManager(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * The incoming Authentication's credentials is the JWT token (String).
     * We validate it and return an authenticated Authentication with roles.
     */
    @Override
    public Mono<Authentication> authenticate(Authentication authentication) throws AuthenticationException {
        String token = (String) authentication.getCredentials();
        if (token == null || token.isBlank()) {
            return Mono.empty();
        }

        try {
            // validate token (signature + expiry)
            jwtUtil.validateToken(token);

            // build authorities
            List<SimpleGrantedAuthority> authorities = jwtUtil.getRoles(token).stream()
                    .map(r -> {
                        // normalize role format (ensure ROLE_ prefix if you use hasRole checks)
                        String role = r.startsWith("ROLE_") ? r : "ROLE_" + r;
                        return new SimpleGrantedAuthority(role);
                    })
                    .collect(Collectors.toList());

            String username = jwtUtil.getUsername(token);
            Long userId = jwtUtil.getUserId(token);
            // store username as principal, token as credentials (or null)
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(username, token, authorities);
            // optional: you can set details (userId) if needed
            auth.setDetails(userId);
            return Mono.just(auth);
        } catch (ExpiredJwtException ex) {
            return Mono.error(ex);
        } catch (Exception ex) {
            return Mono.error(ex);
        }
    }
}
