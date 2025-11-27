package com.tpi.logistica.solicitudes.dto.tramo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TramoResponse(
    long idTramo,
    String origen,
    String destino,
    String tipoTramo,
    String estado,
    BigDecimal costoReal,
    LocalDateTime fechaHoraInicio,
    LocalDateTime fechaHoraFin,
    Integer idCamion
) {}
