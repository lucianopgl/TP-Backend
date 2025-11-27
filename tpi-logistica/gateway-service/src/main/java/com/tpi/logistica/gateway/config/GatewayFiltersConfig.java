package com.tpi.logistica.gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;

import java.util.UUID;

@Configuration
public class GatewayFiltersConfig {

    private static final Logger logger = LoggerFactory.getLogger(GatewayFiltersConfig.class);

    @Bean
    public GlobalFilter correlationIdFilter() {
        return (exchange, chain) -> {
            String correlationId = getCorrelationId(exchange);
            logger.debug("Procesando petición con Correlation-ID: {}", correlationId);

            ServerHttpRequest request = exchange.getRequest();

            // FIX: Crear una copia mutable de los headers
            HttpHeaders headers = new HttpHeaders();
            headers.putAll(request.getHeaders());
            
            // Agregar nuestro header sin miedo a ReadOnlyHttpHeaders
            headers.add("X-Correlation-Id", correlationId);

            // Decorar la petición original con los nuevos headers
            ServerHttpRequest newRequest = new ServerHttpRequestDecorator(request) {
                @Override
                public HttpHeaders getHeaders() {
                    return headers;
                }
            };

            // Seguir la cadena con la petición decorada
            return chain.filter(exchange.mutate().request(newRequest).build());
        };
    }

    private String getCorrelationId(org.springframework.web.server.ServerWebExchange exchange) {
        var headers = exchange.getRequest().getHeaders().get("X-Correlation-Id");
        if (headers != null && !headers.isEmpty()) {
            return headers.get(0);
        }
        return UUID.randomUUID().toString();
    }
}