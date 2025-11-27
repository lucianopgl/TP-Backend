package com.tpi.logistica.solicitudes.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cliente HTTP para comunicación con maps-adapter
 * Capa de infraestructura - solo realiza llamadas HTTP
 */
@Service
public class MapsHttpClient {
    
    private static final Logger logger = LoggerFactory.getLogger(MapsHttpClient.class);
    
    private final WebClient webClient;
    private final String mapsServiceUrl;
    
    public MapsHttpClient(WebClient webClient,
                         @Value("${maps.service.url}") String mapsServiceUrl) {
        this.webClient = webClient;
        this.mapsServiceUrl = mapsServiceUrl;
    }
    
    /**
     * Calcula la distancia entre dos ubicaciones
     * GET /api/distancia?origen={origen}&destino={destino}
     */
    public DistanciaResponse calcularDistancia(String origen, String destino) {
        try {
            logger.info("Calculando distancia: {} -> {}", origen, destino);
            
            DistanciaResponse response = webClient.get()
                    .uri(mapsServiceUrl + "/api/distancia?origen={origen}&destino={destino}",
                            origen, destino)
                    .retrieve()
                    .bodyToMono(DistanciaResponse.class)
                    .block();
                    
            logger.info("Distancia calculada: {} km", response != null ? response.distanciaKm() : "null");
            return response;
            
        } catch (Exception e) {
            logger.error("Error al calcular distancia de {} a {}: {}", origen, destino, e.getMessage());
            throw new RuntimeException("Error al comunicarse con maps-service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Calcula distancia y tiempo estimado
     * Retorna distancia en kilómetros y tiempo en horas
     */
    public DistanciaYTiempoEstimado calcularDistanciaYTiempo(String origen, String destino) {
        DistanciaResponse response = calcularDistancia(origen, destino);
        
        if (response == null) {
            throw new RuntimeException("No se pudo calcular la distancia");
        }
        
        // Calcular tiempo estimado: asumiendo velocidad promedio de 60 km/h
        double tiempoEstimadoHoras = response.distanciaKm() / 60.0;
        
        return new DistanciaYTiempoEstimado(
                response.distanciaKm(),
                tiempoEstimadoHoras,
                response.origen(),
                response.destino()
        );
    }
    
    // DTOs internos para comunicación con maps-adapter
    
    public record DistanciaResponse(
            String origen,
            String destino,
            Double distanciaKm,
            String duracion
    ) {}
    
    public record DistanciaYTiempoEstimado(
            Double distanciaKm,
            Double tiempoEstimadoHoras,
            String origen,
            String destino
    ) {}
}
