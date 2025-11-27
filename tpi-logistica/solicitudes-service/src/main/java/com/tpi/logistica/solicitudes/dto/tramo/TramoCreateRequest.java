package com.tpi.logistica.solicitudes.dto.tramo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TramoCreateRequest(
        @NotBlank(message = "El origen es requerido")
        String origen,
        
        @NotBlank(message = "El destino es requerido")
        String destino,
        
        @NotNull(message = "El tipo de tramo es requerido")
        @Positive(message = "El ID del tipo de tramo debe ser positivo")
        Integer idTipoTramo,
        
        Integer idRuta
) {
}
