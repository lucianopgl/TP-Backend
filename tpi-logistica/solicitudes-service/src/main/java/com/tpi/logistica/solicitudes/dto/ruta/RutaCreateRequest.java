package com.tpi.logistica.solicitudes.dto.ruta;

import com.tpi.logistica.solicitudes.dto.tramo.TramoCreateRequest;

import java.util.List;

public record RutaCreateRequest(
        Integer cantTramos,
        Integer cantDepositos,
        Integer idSolicitud,
        List<TramoCreateRequest> tramos
) {
}
