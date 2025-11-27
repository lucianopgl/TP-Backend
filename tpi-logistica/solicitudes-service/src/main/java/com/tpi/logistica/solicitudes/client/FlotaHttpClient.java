package com.tpi.logistica.solicitudes.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cliente HTTP para comunicación con flota-service
 * Capa de infraestructura - solo realiza llamadas HTTP
 */
@Service
public class FlotaHttpClient {
    
    private static final Logger logger = LoggerFactory.getLogger(FlotaHttpClient.class);
    
    private final WebClient webClient;
    private final String flotaServiceUrl;
    
    public FlotaHttpClient(WebClient webClient,
                      @Value("${flota.service.url}") String flotaServiceUrl) {
        this.webClient = webClient;
        this.flotaServiceUrl = flotaServiceUrl;
    }
    
    /**
     * Obtiene la lista de camiones elegibles según peso y volumen
     * GET /api/camiones/elegibles?peso={peso}&volumen={volumen}
     */
    public List<CamionResponse> obtenerCamionesElegibles(BigDecimal peso, BigDecimal volumen) {
        try {
            logger.info("Consultando camiones elegibles: peso={}, volumen={}", peso, volumen);
            
            return webClient.get()
                    .uri(flotaServiceUrl + "/api/camiones/elegibles?peso={peso}&volumen={volumen}",
                            peso, volumen)
                    .retrieve()
                    .bodyToFlux(CamionResponse.class)
                    .collectList()
                    .block();
                    
        } catch (Exception e) {
            logger.error("Error al consultar camiones elegibles: {}", e.getMessage());
            throw new RuntimeException("Error al comunicarse con flota-service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtiene un camión por ID
     * GET /api/camiones?estado=DISPONIBLE
     */
    public List<CamionResponse> obtenerCamionesPorEstado(String estado) {
        try {
            logger.info("Consultando camiones por estado: {}", estado);
            
            return webClient.get()
                    .uri(flotaServiceUrl + "/api/camiones?estado={estado}", estado)
                    .retrieve()
                    .bodyToFlux(CamionResponse.class)
                    .collectList()
                    .block();
                    
        } catch (Exception e) {
            logger.error("Error al consultar camiones por estado: {}", e.getMessage());
            throw new RuntimeException("Error al comunicarse con flota-service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Actualiza la disponibilidad de un camión
     * PATCH /api/camiones/{id}/disponibilidad
     */
    public void actualizarDisponibilidad(Integer idCamion, String nuevoEstado) {
        try {
            logger.info("Actualizando disponibilidad camión {}: {}", idCamion, nuevoEstado);
            
            ActualizarDisponibilidadRequest request = new ActualizarDisponibilidadRequest(nuevoEstado);
            
            webClient.patch()
                    .uri(flotaServiceUrl + "/api/camiones/{id}/disponibilidad", idCamion)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(CamionResponse.class)
                    .block();
                    
            logger.info("Disponibilidad actualizada exitosamente para camión {}", idCamion);
            
        } catch (Exception e) {
            logger.error("Error al actualizar disponibilidad del camión {}: {}", idCamion, e.getMessage());
            throw new RuntimeException("Error al comunicarse con flota-service: " + e.getMessage(), e);
        }
    }
    
    // DTOs internos para comunicación con flota-service
    
    public record CamionResponse(
            Integer id,
            String patente,
            String estado,
            BigDecimal capacidadPeso,
            BigDecimal capacidadVolumen
    ) {}
    
    public record ActualizarDisponibilidadRequest(
            String nuevoEstado
    ) {}
}
