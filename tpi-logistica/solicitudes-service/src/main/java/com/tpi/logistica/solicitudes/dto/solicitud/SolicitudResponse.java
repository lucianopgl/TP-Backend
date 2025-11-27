package com.tpi.logistica.solicitudes.dto.solicitud;

import com.tpi.logistica.solicitudes.dto.ruta.RutaResumenDto;
import java.math.BigDecimal;

public record SolicitudResponse(
        Integer idSolicitud,
        Integer idCliente,
        Integer idContenedor,
        BigDecimal costoEstimado,
        BigDecimal tiempoEstimado,
        BigDecimal costoFinal,
        BigDecimal tiempoReal,
        String estado,
        RutaResumenDto ruta
) {}
