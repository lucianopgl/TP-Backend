package com.tpi.logistica.solicitudes.dto.solicitud;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CerrarSolicitudRequest(
        @Digits(integer=8, fraction=2) @PositiveOrZero BigDecimal costoFinal,
        @Digits(integer=8, fraction=2) @PositiveOrZero BigDecimal tiempoReal) {
}
