package com.tpi.logistica.clientes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para respuesta de contenedores pendientes (no entregados)
 * RF09 - Consultar Contenedores Pendientes
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorPendienteResponse {
    private Integer idContenedor;
    private String dni; // Cliente propietario
    private String nombreCliente;
    private Double peso;
    private Double volumen;
    private Integer idEstado;
    private String nombreEstado; // RETIRADO, EN_VIAJE, EN_DEPOSITO
    private String ubicacionActual; // Ubicación actual aproximada según estado
}
