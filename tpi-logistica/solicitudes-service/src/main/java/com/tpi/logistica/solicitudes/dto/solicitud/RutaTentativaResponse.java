package com.tpi.logistica.solicitudes.dto.solicitud;

import com.tpi.logistica.solicitudes.dto.tramo.TramoTentativoDto;
import java.math.BigDecimal;
import java.util.List;

public record RutaTentativaResponse(
    Integer idSolicitud,
    String origen,
    String destino,
    Integer idContenedor,
    List<TramoTentativoDto> tramos,
    BigDecimal distanciaTotal,
    BigDecimal tiempoEstimadoHoras,
    BigDecimal costoEstimado,
    String mensaje
) {}
