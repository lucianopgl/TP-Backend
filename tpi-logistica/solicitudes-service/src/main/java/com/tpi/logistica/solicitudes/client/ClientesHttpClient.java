package com.tpi.logistica.solicitudes.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Cliente HTTP para comunicación con clientes-service
 * Capa de infraestructura - solo realiza llamadas HTTP
 */
@Component
public class ClientesHttpClient {
    
    private static final Logger logger = LoggerFactory.getLogger(ClientesHttpClient.class);
    
    private final WebClient webClient;
    private final String clientesServiceUrl;
    
    public ClientesHttpClient(WebClient webClient,
                             @Value("${clientes.service.url}") String clientesServiceUrl) {
        this.webClient = webClient;
        this.clientesServiceUrl = clientesServiceUrl;
    }
    
    /**
     * Obtiene dimensiones (peso y volumen) de un contenedor
     */
    public DimensionesContenedorResponse obtenerDimensionesContenedor(Integer idContenedor) {
        logger.info("HTTP GET: Obteniendo dimensiones del contenedor {}", idContenedor);
        
        try {
            return webClient.get()
                    .uri(clientesServiceUrl + "/api/contenedores/dimensiones/" + idContenedor)
                    .retrieve()
                    .bodyToMono(DimensionesContenedorResponse.class)
                    .block();
        } catch (Exception e) {
            logger.error("Error al obtener dimensiones del contenedor {}: {}", idContenedor, e.getMessage());
            throw new RuntimeException("No se pudieron obtener las dimensiones del contenedor " + idContenedor, e);
        }
    }
    
    /**
     * DTO para respuesta de dimensiones del contenedor
     */
    public record DimensionesContenedorResponse(
            Integer idContenedor,
            Double peso,
            Double volumen
    ) {}
}
