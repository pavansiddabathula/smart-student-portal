package com.techcode.studentmgmt.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.techcode.studentmgmt.utils.JwtUtilBackend;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import io.jsonwebtoken.Claims;

import java.util.List;
import java.util.stream.Collectors;

public class JwtBackendFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtBackendFilter.class);

    private final JwtUtilBackend jwtUtil;

    public JwtBackendFilter(JwtUtilBackend jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        log.info("JwtBackendFilter: Authorization header = {}", authHeader);

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            // No token -> let Spring Security handle (it might require auth later)
            log.debug("JwtBackendFilter: no Bearer token found, continuing filter chain");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();
        try {
            Claims claims = jwtUtil.parseClaims(token); // reuse your JwtUtilBackend parse method (if you add one)
            log.info("JwtBackendFilter: token valid for user: {}, claims: role={}", claims.getSubject(), claims.get("role"));

            // build authorities
            Object roleObj = claims.get("role");
            List<SimpleGrantedAuthority> authorities = List.of();
            if (roleObj != null) {
                String role = String.valueOf(roleObj);
                String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
                authorities = List.of(new SimpleGrantedAuthority(roleWithPrefix));
            }

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
            // set details if you want
            auth.setDetails(claims.get("userId"));
            SecurityContextHolder.getContext().setAuthentication(auth);

            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            log.warn("JwtBackendFilter: token invalid or expired: {}", ex.getMessage());
            // return 401 to client
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid or expired token\"}");
        }
    }
}
