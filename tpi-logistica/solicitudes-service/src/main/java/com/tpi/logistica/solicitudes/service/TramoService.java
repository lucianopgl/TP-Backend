package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.dto.tramo.*;

public interface TramoService {
    TramoResponse crear(TramoCreateRequest request, Integer idRuta);
    TramoResponse asignarCamion(Integer id, AsignarCamionRequest request);
    TramoResponse iniciar(Integer id);
    TramoResponse finalizar(Integer id, FinalizarTramoRequest request);
}
