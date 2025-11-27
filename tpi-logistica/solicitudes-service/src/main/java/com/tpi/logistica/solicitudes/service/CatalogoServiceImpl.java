package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.domain.Estado;
import com.tpi.logistica.solicitudes.domain.Solicitud;
import com.tpi.logistica.solicitudes.dto.catalogo.*;
import com.tpi.logistica.solicitudes.dto.solicitud.SolicitudResponse;
import com.tpi.logistica.solicitudes.repositories.EstadoRepository;
import com.tpi.logistica.solicitudes.repositories.SolicitudRepository;
import com.tpi.logistica.solicitudes.repositories.TipoTramoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogoServiceImpl implements CatalogoService {

    private final EstadoRepository estadoRepository;
    private final TipoTramoRepository tipoTramoRepository;
    private final SolicitudRepository solicitudRepository;

    public CatalogoServiceImpl(EstadoRepository estadoRepository,
                               TipoTramoRepository tipoTramoRepository, SolicitudRepository solicitudRepository) {
        this.estadoRepository = estadoRepository;
        this.tipoTramoRepository = tipoTramoRepository;
        this.solicitudRepository = solicitudRepository;
    }

    @Override
    public List<EstadoDto> listarEstados() {
        return estadoRepository.findAll().stream()
            .map(estado -> new EstadoDto(
                estado.getIdEstado(),
                estado.getNombre()))
            .toList();
    }

    @Override
    public List<TipoTramoDto> listarTiposTramo() {
        return tipoTramoRepository.findAll().stream()
            .map(tipo -> new TipoTramoDto(
                tipo.getIdTipoTramo(),
                tipo.getNombre()))
            .toList();
    }



}