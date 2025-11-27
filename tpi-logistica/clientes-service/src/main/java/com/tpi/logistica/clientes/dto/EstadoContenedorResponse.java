package com.tpi.logistica.clientes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para obtener el estado de un contenedor
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoContenedorResponse {
    private Integer idContenedor;
    private Integer idEstado;
    private String nombreEstado;
}
