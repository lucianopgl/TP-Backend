package com.tpi.logistica.solicitudes.dto.tramo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AsignarCamionRequest(
    @NotNull(message = "El ID del camión es requerido")
    @Positive(message = "El ID del camión debe ser positivo")
    int idCamion
) {}
