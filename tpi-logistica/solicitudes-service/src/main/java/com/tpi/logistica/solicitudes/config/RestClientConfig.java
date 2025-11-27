package com.tpi.logistica.solicitudes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuración de clientes HTTP para comunicación con otros microservicios
 */
@Configuration
public class RestClientConfig {
    
    /**
     * WebClient Bean para comunicación reactiva con otros microservicios
     * (flota-service, operaciones-service, maps-adapter)
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024)) // 16MB buffer
                .build();
    }
}
