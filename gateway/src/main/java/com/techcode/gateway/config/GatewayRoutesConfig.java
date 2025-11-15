package com.techcode.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.techcode.gateway.filter.JwtGatewayFilter;
import com.techcode.gateway.filter.RequestLoggingFilter;

@Configuration
public class GatewayRoutesConfig {

	@Value("${route.studentmgmt.url}")
    private String sspUrl;

    private final JwtGatewayFilter jwtFilter;
    private final RequestLoggingFilter loggingFilter;

    public GatewayRoutesConfig(JwtGatewayFilter jwtFilter, RequestLoggingFilter loggingFilter) {
        this.jwtFilter = jwtFilter;
        this.loggingFilter = loggingFilter;
    }

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Public auth route
                .route("auth-route", r -> r.path("/api/auth/**")
                        .filters(f -> f.filter(loggingFilter))
                        .uri(sspUrl))
                // Public student registration
                .route("student-register-route", r -> r.path("/api/students/register")
                        .filters(f -> f.filter(loggingFilter))
                        .uri(sspUrl))
                // Public admin registration
                .route("admin-register-route", r -> r.path("/api/admins/register")
                        .filters(f -> f.filter(loggingFilter))
                        .uri(sspUrl))
                // All other APIs (currently public)
                .route("all-apis-route", r -> r.path("/api/**")
                        .filters(f -> f.filter(loggingFilter))
                        .uri(sspUrl))
                .build();
    }

}
