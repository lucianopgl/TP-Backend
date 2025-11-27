package com.tpi.logistica.flota.dto.mappers;

import com.tpi.logistica.flota.domain.Tarifa;
import com.tpi.logistica.flota.dto.responses.TarifaResponse;

public class TarifaMapper {
    public static TarifaResponse toResponse(Tarifa t) {
        return new TarifaResponse(t.getId(), t.getDescripcion(), t.getValor());
    }
}
