package com.tpi.logistica.solicitudes.service.integration;

import com.tpi.logistica.solicitudes.client.ClientesHttpClient;
import com.tpi.logistica.solicitudes.client.ClientesHttpClient.DimensionesContenedorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Servicio de integración con clientes-service
 * Maneja la lógica de negocio para la comunicación con el servicio de clientes
 */
@Service
public class ClientesIntegrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ClientesIntegrationService.class);
    
    private final ClientesHttpClient clientesHttpClient;
    
    public ClientesIntegrationService(ClientesHttpClient clientesHttpClient) {
        this.clientesHttpClient = clientesHttpClient;
    }
    
    /**
     * Obtiene las dimensiones de un contenedor
     */
    public DimensionesContenedor obtenerDimensionesContenedor(Integer idContenedor) {
        logger.info("Obteniendo dimensiones del contenedor {}", idContenedor);
        
        DimensionesContenedorResponse response = clientesHttpClient.obtenerDimensionesContenedor(idContenedor);
        
        if (response == null) {
            throw new RuntimeException("No se encontró el contenedor con ID " + idContenedor);
        }
        
        return new DimensionesContenedor(
                response.idContenedor(),
                response.peso(),
                response.volumen()
        );
    }
    
    /**
     * Valida que un contenedor existe
     */
    public boolean validarContenedorExiste(Integer idContenedor) {
        try {
            logger.info("Validando existencia del contenedor {}", idContenedor);
            obtenerDimensionesContenedor(idContenedor);
            return true;
        } catch (Exception e) {
            logger.error("Error al validar contenedor {}: {}", idContenedor, e.getMessage());
            return false;
        }
    }
    
    /**
     * DTO con dimensiones del contenedor
     */
    public record DimensionesContenedor(
            Integer idContenedor,
            Double peso,
            Double volumen
    ) {}
}
