package com.techcode.gateway.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.server.context.ServerSecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class JwtServerSecurityContextRepository implements ServerSecurityContextRepository {

    private final JwtReactiveAuthenticationManager authenticationManager;

    private final String headerName;
    private final String prefix;

    public JwtServerSecurityContextRepository(JwtReactiveAuthenticationManager authenticationManager,
                                             @org.springframework.beans.factory.annotation.Value("${jwt.header:Authorization}") String headerName,
                                             @org.springframework.beans.factory.annotation.Value("${jwt.prefix:Bearer }") String prefix) {
        this.authenticationManager = authenticationManager;
        this.headerName = headerName;
        this.prefix = prefix;
    }

    @Override
    public Mono<Void> save(ServerWebExchange exchange, SecurityContext context) {
        // We don't persist the SecurityContext server-side in API gateway; stateless
        return Mono.empty();
    }

    @Override
    public Mono<SecurityContext> load(ServerWebExchange exchange) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(headerName);
        if (authHeader == null || !authHeader.startsWith(prefix)) {
            return Mono.empty();
        }

        String token = authHeader.substring(prefix.length()).trim();
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(null, token);
        return authenticationManager.authenticate(authToken)
                .map(auth -> new SecurityContextImpl(auth));
    }
}
