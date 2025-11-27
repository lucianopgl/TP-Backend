package com.tpi.logistica.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Configuración de seguridad con JWT para el Gateway
 * Se activa cuando el profile NO es 'local'
 */
@Configuration
@EnableWebFluxSecurity
@Profile("!local")
@Slf4j
public class SecurityConfigJwt {

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    @Bean
    ReactiveJwtDecoder jwtDecoder() {
        log.info("🔐 Configurando JWT Decoder con JWK Set URI: {}", jwkSetUri);
        return NimbusReactiveJwtDecoder.withJwkSetUri(jwkSetUri).build();
    }

    @Bean
    SecurityWebFilterChain security(ServerHttpSecurity http) {
        log.info("🔐 Configurando Security con JWT - Actuator liberado");
        
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        // Permitir OPTIONS para CORS preflight
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        
                        // 🔓 PERMITIR TODOS LOS ENDPOINTS DE ACTUATOR (Health, Info, Routes, etc.)
                        .pathMatchers("/actuator/**").permitAll()
                        
                        // 🔓 PERMITIR DOCUMENTACIÓN OPENAPI (Swagger del Gateway)
                        .pathMatchers("/webjars/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()

                        // Todas las demás rutas requieren autenticación
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakJwtAuthenticationConverter())))
                .build();
    }
}