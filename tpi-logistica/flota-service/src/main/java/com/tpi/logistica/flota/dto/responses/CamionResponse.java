// responses/CamionResponse.java
package com.tpi.logistica.flota.dto.responses;
import java.math.BigDecimal;
public record CamionResponse(
        Integer id, String nombreTransportista, String telefono,
        BigDecimal capacidadPeso, BigDecimal capacidadVolumen,
        Boolean disponibilidad, BigDecimal costo,
        Integer idTarifa, String tarifaDescripcion,
        Integer idEstado, String estado
) {}
