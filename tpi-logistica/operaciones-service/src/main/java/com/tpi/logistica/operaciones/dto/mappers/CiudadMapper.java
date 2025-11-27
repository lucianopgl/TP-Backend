package com.tpi.logistica.operaciones.dto.mappers;

import com.tpi.logistica.operaciones.domain.Ciudad;
import com.tpi.logistica.operaciones.dto.requests.CrearCiudadRequest;
import com.tpi.logistica.operaciones.dto.responses.CiudadResponse;
import org.springframework.stereotype.Component;

@Component
public class CiudadMapper {

    public Ciudad toEntity(CrearCiudadRequest request) {
        if (request == null) {
            return null;
        }
        Ciudad ciudad = new Ciudad();
        ciudad.setNombre(request.getNombre());
        return ciudad;
    }

    public CiudadResponse toResponse(Ciudad ciudad) {
        if (ciudad == null) {
            return null;
        }
        return new CiudadResponse(
            ciudad.getIdCiudad(),
            ciudad.getNombre()
        );
    }
}
