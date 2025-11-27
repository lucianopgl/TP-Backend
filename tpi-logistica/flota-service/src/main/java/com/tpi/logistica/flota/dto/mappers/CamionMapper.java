// dto/mappers/CamionMapper.java
package com.tpi.logistica.flota.dto.mappers;
import com.tpi.logistica.flota.domain.Camion;
import com.tpi.logistica.flota.dto.responses.CamionResponse;

public class CamionMapper {
    public static CamionResponse toResponse(Camion c){
        return new CamionResponse(
                c.getId(), c.getNombreTransportista(), c.getTelefono(),
                c.getCapacidadPeso(), c.getCapacidadVolumen(),
                c.getDisponibilidad(), c.getCosto(),
                c.getTarifa().getId(), c.getTarifa().getDescripcion(),
                c.getEstado().getId(), c.getEstado().getNombre()
        );
    }
}
