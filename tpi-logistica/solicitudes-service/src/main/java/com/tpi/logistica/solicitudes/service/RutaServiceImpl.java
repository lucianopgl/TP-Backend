package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.domain.Ruta;
import com.tpi.logistica.solicitudes.domain.Tramo;
import com.tpi.logistica.solicitudes.dto.ruta.RutaResponse;
import com.tpi.logistica.solicitudes.dto.tramo.TramoResponse;
import com.tpi.logistica.solicitudes.repositories.RutaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RutaServiceImpl implements RutaService {
    
    private final RutaRepository rutaRepository;

    public RutaServiceImpl(RutaRepository rutaRepository) {
        this.rutaRepository = rutaRepository;
    }

    @Override
    public List<RutaResponse> listar() {
        return rutaRepository.findAll().stream()
            .map(ruta -> {
                List<TramoResponse> tramos = ruta.getTramos().stream()
                    .map(this::mapTramoToResponse)
                    .toList();
                
                return new RutaResponse(
                    ruta.getIdRuta(),
                    ruta.getCantTramos(),
                    ruta.getCantDepositos(),
                    tramos);
            })
            .toList();
    }

    @Override
    public RutaResponse obtener(Integer id) {
        Ruta ruta = rutaRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró la ruta con id " + id));

        List<TramoResponse> tramos = ruta.getTramos().stream()
            .map(this::mapTramoToResponse)
            .toList();
        
        return new RutaResponse(
            ruta.getIdRuta(),
            ruta.getCantTramos(),
            ruta.getCantDepositos(),
            tramos);
    }

    @Override
    public List<TramoResponse> listarTramos(Integer idRuta) {
        Ruta ruta = rutaRepository.findById(idRuta)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró la ruta con id " + idRuta));
        
        return ruta.getTramos().stream()
            .map(this::mapTramoToResponse)
            .toList();
    }

    private TramoResponse mapTramoToResponse(Tramo tramo) {
        return new TramoResponse(
            tramo.getIdTramo(),
            tramo.getOrigen(),
            tramo.getDestino(),
            tramo.getTipoTramo().getNombre(),
            tramo.getEstado().getNombre(),
            tramo.getCostoReal(),
            tramo.getFechaHoraInicio(),
            tramo.getFechaHoraFin(),
            tramo.getIdCamion());
    }
}