package com.tpi.logistica.solicitudes.dto.ruta;

import java.util.List;
import com.tpi.logistica.solicitudes.dto.tramo.TramoResponse;

public record RutaResponse(
    Integer idRuta,
    Integer cantTramos,
    Integer cantDepositos,
    List<TramoResponse> tramos
) {}
