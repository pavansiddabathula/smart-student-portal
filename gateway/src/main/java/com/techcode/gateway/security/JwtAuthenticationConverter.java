package com.techcode.gateway.security;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Converts the incoming ServerWebExchange into an Authentication whose
 * credentials are the raw JWT string.
 */
public class JwtAuthenticationConverter implements ServerAuthenticationConverter {

	private final String headerName;
	private final String prefix;

	public JwtAuthenticationConverter(String headerName, String prefix) {
		this.headerName = headerName;
		this.prefix = prefix;
	}

	@Override
	public Mono<Authentication> convert(ServerWebExchange exchange) {
		ServerHttpRequest request = exchange.getRequest();
		String authHeader = request.getHeaders().getFirst(headerName);
		if (authHeader == null || !authHeader.startsWith(prefix)) {
			return Mono.empty();
		}
		String token = authHeader.substring(prefix.length()).trim();
		// principal = null, credentials = token
		return Mono.just(new UsernamePasswordAuthenticationToken(null, token));
	}
}
