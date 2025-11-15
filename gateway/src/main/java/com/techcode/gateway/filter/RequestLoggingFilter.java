package com.techcode.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
public class RequestLoggingFilter implements GatewayFilter {

    private final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        long start = System.currentTimeMillis();

        // Log incoming request to gateway
        log.info("Incoming -> {} {}", request.getMethod(), request.getURI());

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long time = System.currentTimeMillis() - start;

            // Correctly get backend URL
            URI backendUri = exchange.getAttribute("org.springframework.cloud.gateway.support.ServerWebExchangeUtils.gatewayRequestUrl");

            if (backendUri != null) {
                log.info("Forwarded -> {} {}", request.getMethod(), backendUri);
            }

            // Log outgoing response from gateway
            log.info("Outgoing <- {} {} ({} ms)", request.getMethod(), request.getURI(), time);
        }));
    }
}
