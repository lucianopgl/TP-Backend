package com.tpi.logistica.flota.dto.responses;

import java.math.BigDecimal;

public record TarifaResponse(
        Integer id,
        String descripcion,
        BigDecimal valor
) {}
