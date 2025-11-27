package com.tpi.logistica.solicitudes.dto.ruta;

public record RutaResumenDto(
    Integer idRuta,
    Integer cantTramos,
    Integer cantDepositos
) {}