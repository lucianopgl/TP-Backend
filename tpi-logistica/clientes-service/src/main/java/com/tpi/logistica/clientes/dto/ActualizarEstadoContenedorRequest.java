package com.tpi.logistica.clientes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para actualizar el estado de un contenedor
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActualizarEstadoContenedorRequest {
    private Integer idEstado;
}
