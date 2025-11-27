package com.tpi.logistica.solicitudes.dto.solicitud;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SolicitudUpdateRutaRequest(
    @NotNull(message = "El ID de la ruta es requerido")
    @Positive(message = "El ID de la ruta debe ser positivo")
    long idRuta
) {}