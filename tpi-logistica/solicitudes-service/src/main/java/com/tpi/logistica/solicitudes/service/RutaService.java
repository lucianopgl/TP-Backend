package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.dto.ruta.RutaResponse;
import java.util.List;

import com.tpi.logistica.solicitudes.dto.solicitud.SolicitudResponse;
import com.tpi.logistica.solicitudes.dto.tramo.TramoResponse;

public interface RutaService {
    List<RutaResponse> listar();
    RutaResponse obtener(Integer id);
    List<TramoResponse> listarTramos(Integer idRuta);
}
