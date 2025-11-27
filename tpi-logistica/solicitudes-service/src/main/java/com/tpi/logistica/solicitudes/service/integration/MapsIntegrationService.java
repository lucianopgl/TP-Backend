package com.tpi.logistica.solicitudes.service.integration;

import com.tpi.logistica.solicitudes.client.MapsHttpClient;
import com.tpi.logistica.solicitudes.client.MapsHttpClient.DistanciaResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Servicio de integración con maps-adapter
 * Maneja la lógica de negocio para cálculo de distancias y tiempos estimados
 */
@Service
public class MapsIntegrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(MapsIntegrationService.class);
    
    private static final double VELOCIDAD_PROMEDIO_KM_H = 60.0;
    
    private final MapsHttpClient mapsHttpClient;
    
    public MapsIntegrationService(MapsHttpClient mapsHttpClient) {
        this.mapsHttpClient = mapsHttpClient;
    }
    
    /**
     * Calcula la distancia entre dos ubicaciones
     */
    public DistanciaResponse calcularDistancia(String origen, String destino) {
        logger.info("Calculando distancia: {} -> {}", origen, destino);
        return mapsHttpClient.calcularDistancia(origen, destino);
    }
    
    /**
     * Calcula distancia y tiempo estimado de viaje
     * Aplica lógica de negocio para el cálculo del tiempo
     */
    public DatosViaje calcularDatosViaje(String origen, String destino) {
        logger.info("Calculando datos completos de viaje: {} -> {}", origen, destino);
        
        DistanciaResponse distancia = mapsHttpClient.calcularDistancia(origen, destino);
        
        if (distancia == null || distancia.distanciaKm() == null) {
            throw new RuntimeException("No se pudo calcular la distancia entre " + origen + " y " + destino);
        }
        
        // Calcular tiempo estimado basado en velocidad promedio
        double tiempoEstimadoHoras = distancia.distanciaKm() / VELOCIDAD_PROMEDIO_KM_H;
        
        logger.info("Distancia: {} km, Tiempo estimado: {} horas", 
                   distancia.distanciaKm(), String.format("%.2f", tiempoEstimadoHoras));
        
        return new DatosViaje(
                distancia.distanciaKm(),
                tiempoEstimadoHoras,
                distancia.origen(),
                distancia.destino()
        );
    }
    
    /**
     * DTO con información completa del viaje
     */
    public record DatosViaje(
            Double distanciaKm,
            Double tiempoEstimadoHoras,
            String origen,
            String destino
    ) {}
}
