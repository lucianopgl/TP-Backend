package com.tpi.logistica.flota.dto.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ActualizarTarifaRequest(
        @NotBlank String descripcion,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valor
) {}
