package com.tpi.logistica.solicitudes.dto.tramo;

import java.math.BigDecimal;

public record TramoTentativoDto(
    String origen,
    String destino,
    String tipoTramo,
    BigDecimal distanciaKm,
    BigDecimal tiempoEstimadoHoras,
    BigDecimal costoEstimado,
    Integer ordenTramo
) {}
