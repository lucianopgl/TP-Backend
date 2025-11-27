package com.tpi.logistica.clientes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para exponer dimensiones de un contenedor
 * Utilizado por flota_service para cálculo de restricciones de camión
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DimensionesContenedorResponse {
    private Integer idContenedor;
    private Double peso;
    private Double volumen;
}
