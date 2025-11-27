package com.tpi.logistica.solicitudes.dto.tramo;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

public record FinalizarTramoRequest(
    @DecimalMin(value = "0.0", inclusive = false, message = "El costo real debe ser mayor a 0")
    BigDecimal costoReal
) {}
