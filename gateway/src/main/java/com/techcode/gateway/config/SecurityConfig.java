package com.techcode.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import com.techcode.gateway.filter.RequestLoggingFilter;
import com.techcode.gateway.security.JwtAuthenticationConverter;
import com.techcode.gateway.security.JwtReactiveAuthenticationManager;
import com.techcode.gateway.security.JwtServerSecurityContextRepository;

@Configuration
public class SecurityConfig {

    private final JwtReactiveAuthenticationManager reactiveAuthManager;
    private final JwtServerSecurityContextRepository securityContextRepository;
    private final RequestLoggingFilter loggingFilter;

    @Value("${jwt.header:Authorization}")
    private String headerName;

    @Value("${jwt.prefix:Bearer }")
    private String prefix;

    public SecurityConfig(JwtReactiveAuthenticationManager reactiveAuthManager,
                          JwtServerSecurityContextRepository securityContextRepository,
                          RequestLoggingFilter loggingFilter) {
        this.reactiveAuthManager = reactiveAuthManager;
        this.securityContextRepository = securityContextRepository;
        this.loggingFilter = loggingFilter;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        AuthenticationWebFilter authWebFilter = new AuthenticationWebFilter(reactiveAuthManager);
        authWebFilter.setServerAuthenticationConverter(new JwtAuthenticationConverter(headerName, prefix));
        authWebFilter.setSecurityContextRepository(securityContextRepository);

        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeExchange(auth -> auth
                        // OAuth2 public endpoints
                        .pathMatchers("/oauth2/**").permitAll()
                        .pathMatchers("/login/**").permitAll()
                        .pathMatchers("/login/oauth2/**").permitAll()

                        // Your existing public routes
                        .pathMatchers("/api/auth/**").permitAll()
                        .pathMatchers("/api/students/register").permitAll()
                        .pathMatchers("/api/admins/register").permitAll()

                        // Protected routes
                        .pathMatchers("/api/admins/**").hasRole("ADMIN")
                        .pathMatchers("/api/students/**").hasAnyRole("STUDENT","ADMIN")
                        .pathMatchers("/api/**").authenticated()

                        .anyExchange().denyAll()
                )
                .addFilterAt(authWebFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }


    // CORS config same as earlier
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
