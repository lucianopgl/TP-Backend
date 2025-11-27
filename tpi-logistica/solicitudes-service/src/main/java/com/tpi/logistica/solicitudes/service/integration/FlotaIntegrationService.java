package com.tpi.logistica.solicitudes.service.integration;

import com.tpi.logistica.solicitudes.client.FlotaHttpClient;
import com.tpi.logistica.solicitudes.client.FlotaHttpClient.CamionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de integración con flota-service
 * Maneja la lógica de negocio para la comunicación con el servicio de flota
 */
@Service
public class FlotaIntegrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(FlotaIntegrationService.class);
    
    private final FlotaHttpClient flotaHttpClient;
    
    public FlotaIntegrationService(FlotaHttpClient flotaHttpClient) {
        this.flotaHttpClient = flotaHttpClient;
    }
    
    /**
     * Valida que un camión existe y está disponible para asignación
     */
    public boolean validarCamionDisponible(Integer idCamion) {
        try {
            logger.info("Validando disponibilidad del camión {}", idCamion);
            
            List<CamionResponse> camionesDisponibles = flotaHttpClient.obtenerCamionesPorEstado("DISPONIBLE");
            
            boolean disponible = camionesDisponibles.stream()
                    .anyMatch(c -> c.id().equals(idCamion));
            
            if (!disponible) {
                logger.warn("El camión {} no está disponible", idCamion);
            }
            
            return disponible;
            
        } catch (Exception e) {
            logger.error("Error al validar camión {}: {}", idCamion, e.getMessage());
            throw new RuntimeException("No se pudo validar la disponibilidad del camión", e);
        }
    }
    
    /**
     * Obtiene camiones elegibles según capacidad de peso y volumen
     */
    public List<CamionResponse> obtenerCamionesElegibles(BigDecimal peso, BigDecimal volumen) {
        logger.info("Buscando camiones elegibles para peso={}, volumen={}", peso, volumen);
        return flotaHttpClient.obtenerCamionesElegibles(peso, volumen);
    }
    
    /**
     * Marca un camión como EN_TRANSITO cuando es asignado a un tramo
     */
    public void marcarCamionEnTransito(Integer idCamion) {
        try {
            logger.info("Marcando camión {} como EN_TRANSITO", idCamion);
            flotaHttpClient.actualizarDisponibilidad(idCamion, "EN_TRANSITO");
        } catch (Exception e) {
            logger.error("Error al marcar camión {} como EN_TRANSITO: {}", idCamion, e.getMessage());
            // No lanzamos excepción para no interrumpir el flujo principal
        }
    }
    
    /**
     * Libera un camión marcándolo como DISPONIBLE cuando finaliza un tramo
     */
    public void liberarCamion(Integer idCamion) {
        try {
            logger.info("Liberando camión {} (marcando como DISPONIBLE)", idCamion);
            flotaHttpClient.actualizarDisponibilidad(idCamion, "DISPONIBLE");
        } catch (Exception e) {
            logger.error("Error al liberar camión {}: {}", idCamion, e.getMessage());
            // No lanzamos excepción para no interrumpir el flujo principal
        }
    }
}
