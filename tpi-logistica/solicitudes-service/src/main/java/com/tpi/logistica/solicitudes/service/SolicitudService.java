package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.dto.solicitud.*;
import java.util.List;

public interface SolicitudService {
    SolicitudResponse crear(SolicitudCreateRequest request);
    List<SolicitudResponse> listar();
    SolicitudResponse obtener(Integer id);
    RutaTentativaResponse calcularRutasTentativas(Integer id, RutaTentativaRequest request);
    SolicitudResponse actualizarEstado(Integer id, Integer idEstado);
    void eliminar(Integer id);
    String obtenerEstado(Integer id);
    SolicitudResponse asignarRuta(Integer idSolicitud, Integer idRuta);
    SolicitudResponse cerrar(Integer id);
}
