package com.tpi.logistica.solicitudes.dto.solicitud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RutaTentativaRequest(
    @NotBlank(message = "El origen es requerido")
    String origen,
    
    @NotBlank(message = "El destino es requerido")
    String destino,
    
    @NotNull(message = "El ID del contenedor es requerido")
    @Positive(message = "El ID del contenedor debe ser positivo")
    Integer idContenedor
) {}
