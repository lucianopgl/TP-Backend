package com.tpi.logistica.operaciones.dto.mappers;

import com.tpi.logistica.operaciones.domain.Ciudad;
import com.tpi.logistica.operaciones.domain.Deposito;
import com.tpi.logistica.operaciones.dto.requests.CrearDepositoRequest;
import com.tpi.logistica.operaciones.dto.responses.CiudadResponse;
import com.tpi.logistica.operaciones.dto.responses.DepositoResponse;
import org.springframework.stereotype.Component;

@Component
public class DepositoMapper {

    public Deposito toEntity(CrearDepositoRequest request, Ciudad ciudad) {
        if (request == null) {
            return null;
        }
        Deposito deposito = new Deposito();
        deposito.setNombre(request.getNombre());
        deposito.setDireccion(request.getDireccion());
        deposito.setLatitud(request.getLatitud());
        deposito.setLongitud(request.getLongitud());
        deposito.setCiudad(ciudad);
        return deposito;
    }

    public DepositoResponse toResponse(Deposito deposito) {
        if (deposito == null) {
            return null;
        }
        
        CiudadResponse ciudadResponse = null;
        if (deposito.getCiudad() != null) {
            ciudadResponse = new CiudadResponse(
                deposito.getCiudad().getIdCiudad(),
                deposito.getCiudad().getNombre()
            );
        }
        
        return new DepositoResponse(
            deposito.getIdDeposito(),
            deposito.getNombre(),
            deposito.getDireccion(),
            deposito.getLatitud(),
            deposito.getLongitud(),
            ciudadResponse
        );
    }
}
