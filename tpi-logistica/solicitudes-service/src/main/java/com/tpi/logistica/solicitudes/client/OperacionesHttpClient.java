package com.tpi.logistica.solicitudes.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Cliente HTTP para comunicación con operaciones-service
 * Capa de infraestructura - solo realiza llamadas HTTP
 */
@Service
public class OperacionesHttpClient {
    
    private static final Logger logger = LoggerFactory.getLogger(OperacionesHttpClient.class);
    
    private final WebClient webClient;
    private final String operacionesServiceUrl;
    
    public OperacionesHttpClient(WebClient webClient,
                                @Value("${operaciones.service.url}") String operacionesServiceUrl) {
        this.webClient = webClient;
        this.operacionesServiceUrl = operacionesServiceUrl;
    }
    
    /**
     * Obtiene todos los depósitos
     * GET /api/v1/depositos
     */
    public List<DepositoResponse> obtenerTodosLosDepositos() {
        try {
            logger.info("Consultando todos los depósitos");
            
            return webClient.get()
                    .uri(operacionesServiceUrl + "/api/v1/depositos")
                    .retrieve()
                    .bodyToFlux(DepositoResponse.class)
                    .collectList()
                    .block();
                    
        } catch (Exception e) {
            logger.error("Error al consultar depósitos: {}", e.getMessage());
            throw new RuntimeException("Error al comunicarse con operaciones-service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtiene un depósito por ID
     * GET /api/v1/depositos/{id}
     */
    public DepositoResponse obtenerDepositoPorId(Long id) {
        try {
            logger.info("Consultando depósito con ID: {}", id);
            
            return webClient.get()
                    .uri(operacionesServiceUrl + "/api/v1/depositos/{id}", id)
                    .retrieve()
                    .bodyToMono(DepositoResponse.class)
                    .block();
                    
        } catch (Exception e) {
            logger.error("Error al consultar depósito {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al comunicarse con operaciones-service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtiene depósitos de una ciudad específica
     * GET /api/v1/depositos/ciudad/{idCiudad}
     */
    public List<DepositoResponse> obtenerDepositosPorCiudad(Long idCiudad) {
        try {
            logger.info("Consultando depósitos de la ciudad: {}", idCiudad);
            
            return webClient.get()
                    .uri(operacionesServiceUrl + "/api/v1/depositos/ciudad/{idCiudad}", idCiudad)
                    .retrieve()
                    .bodyToFlux(DepositoResponse.class)
                    .collectList()
                    .block();
                    
        } catch (Exception e) {
            logger.error("Error al consultar depósitos de ciudad {}: {}", idCiudad, e.getMessage());
            throw new RuntimeException("Error al comunicarse con operaciones-service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtiene todas las ciudades
     * GET /api/v1/ciudades
     */
    public List<CiudadResponse> obtenerTodasLasCiudades() {
        try {
            logger.info("Consultando todas las ciudades");
            
            return webClient.get()
                    .uri(operacionesServiceUrl + "/api/v1/ciudades")
                    .retrieve()
                    .bodyToFlux(CiudadResponse.class)
                    .collectList()
                    .block();
                    
        } catch (Exception e) {
            logger.error("Error al consultar ciudades: {}", e.getMessage());
            throw new RuntimeException("Error al comunicarse con operaciones-service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtiene una ciudad por ID
     * GET /api/v1/ciudades/{id}
     */
    public CiudadResponse obtenerCiudadPorId(Long id) {
        try {
            logger.info("Consultando ciudad con ID: {}", id);
            
            return webClient.get()
                    .uri(operacionesServiceUrl + "/api/v1/ciudades/{id}", id)
                    .retrieve()
                    .bodyToMono(CiudadResponse.class)
                    .block();
                    
        } catch (Exception e) {
            logger.error("Error al consultar ciudad {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al comunicarse con operaciones-service: " + e.getMessage(), e);
        }
    }
    
    // DTOs internos para comunicación con operaciones-service
    
    public record DepositoResponse(
            Long idDeposito,
            String nombre,
            String direccion,
            Long idCiudad,
            String nombreCiudad
    ) {}
    
    public record CiudadResponse(
            Long idCiudad,
            String nombre,
            String provincia,
            String pais,
            Double latitud,
            Double longitud
    ) {}
}
