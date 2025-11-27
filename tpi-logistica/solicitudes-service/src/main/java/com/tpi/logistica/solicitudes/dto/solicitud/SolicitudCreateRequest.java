package com.tpi.logistica.solicitudes.dto.solicitud;

import com.tpi.logistica.solicitudes.domain.Estado;
import com.tpi.logistica.solicitudes.domain.Ruta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SolicitudCreateRequest(
        Integer idCliente,
        Integer idContenedor,
        BigDecimal costoEstimado,
        BigDecimal tiempoEstimado,
        BigDecimal costoFinal,
        BigDecimal tiempoReal,
        Estado estado,
        Ruta ruta
) {}
