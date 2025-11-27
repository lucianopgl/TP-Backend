package com.tpi.logistica.solicitudes.service.integration;

import com.tpi.logistica.solicitudes.client.OperacionesHttpClient;
import com.tpi.logistica.solicitudes.client.OperacionesHttpClient.DepositoResponse;
import com.tpi.logistica.solicitudes.client.OperacionesHttpClient.CiudadResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de integración con operaciones-service
 * Maneja la lógica de negocio para la comunicación con el servicio de operaciones
 */
@Service
public class OperacionesIntegrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(OperacionesIntegrationService.class);
    
    private final OperacionesHttpClient operacionesHttpClient;
    
    public OperacionesIntegrationService(OperacionesHttpClient operacionesHttpClient) {
        this.operacionesHttpClient = operacionesHttpClient;
    }
    
    /**
     * Valida que un depósito existe
     */
    public boolean validarDepositoExiste(Long idDeposito) {
        try {
            logger.info("Validando existencia del depósito {}", idDeposito);
            DepositoResponse deposito = operacionesHttpClient.obtenerDepositoPorId(idDeposito);
            return deposito != null;
        } catch (Exception e) {
            logger.error("Error al validar depósito {}: {}", idDeposito, e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene información de un depósito
     */
    public DepositoResponse obtenerDeposito(Long idDeposito) {
        logger.info("Obteniendo información del depósito {}", idDeposito);
        return operacionesHttpClient.obtenerDepositoPorId(idDeposito);
    }
    
    /**
     * Obtiene todos los depósitos disponibles
     */
    public List<DepositoResponse> listarDepositos() {
        logger.info("Listando todos los depósitos");
        return operacionesHttpClient.obtenerTodosLosDepositos();
    }
    
    /**
     * Obtiene depósitos de una ciudad específica
     */
    public List<DepositoResponse> obtenerDepositosPorCiudad(Long idCiudad) {
        logger.info("Obteniendo depósitos de la ciudad {}", idCiudad);
        return operacionesHttpClient.obtenerDepositosPorCiudad(idCiudad);
    }
    
    /**
     * Valida que una ciudad existe
     */
    public boolean validarCiudadExiste(Long idCiudad) {
        try {
            logger.info("Validando existencia de la ciudad {}", idCiudad);
            CiudadResponse ciudad = operacionesHttpClient.obtenerCiudadPorId(idCiudad);
            return ciudad != null;
        } catch (Exception e) {
            logger.error("Error al validar ciudad {}: {}", idCiudad, e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene información de una ciudad
     */
    public CiudadResponse obtenerCiudad(Long idCiudad) {
        logger.info("Obteniendo información de la ciudad {}", idCiudad);
        return operacionesHttpClient.obtenerCiudadPorId(idCiudad);
    }
    
    /**
     * Obtiene todas las ciudades disponibles
     */
    public List<CiudadResponse> listarCiudades() {
        logger.info("Listando todas las ciudades");
        return operacionesHttpClient.obtenerTodasLasCiudades();
    }
}
