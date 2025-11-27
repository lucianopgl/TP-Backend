package com.tpi.logistica.flota.service;

import com.tpi.logistica.flota.domain.*;
import com.tpi.logistica.flota.dto.requests.*;
import com.tpi.logistica.flota.repo.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CamionService {

    private final CamionRepository camionRepo;
    private final TarifaRepository tarifaRepo;
    private final EstadoCamionRepository estadoRepo;

    public CamionService(CamionRepository c, TarifaRepository t, EstadoCamionRepository e) {
        this.camionRepo = c;
        this.tarifaRepo = t;
        this.estadoRepo = e;
    }

    @Transactional
    public Camion crear(CrearCamionRequest r) {
        var tarifa = tarifaRepo.findById(r.idTarifa())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa inexistente"));

        var estado = estadoRepo.findByNombreIgnoreCase("disponible")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FAILED_DEPENDENCY, "Seed de estados faltante"));

        if (r.capacidadPeso().signum() <= 0 || r.capacidadVolumen().signum() <= 0 || r.costo().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacidades y costo deben ser > 0");
        }
        var c = Camion.builder()
                .nombreTransportista(r.nombreTransportista())
                .telefono(r.telefono())
                .capacidadPeso(r.capacidadPeso())
                .capacidadVolumen(r.capacidadVolumen())
                .costo(r.costo())
                .disponibilidad(true)
                .tarifa(tarifa)
                .estado(estado)
                .build();

        return camionRepo.save(c);
    }

    public List<Camion> elegibles(BigDecimal peso, BigDecimal volumen) {
        return camionRepo.buscarElegibles(peso, volumen);
    }

    @Transactional
    public Camion actualizarDisponibilidad(Integer id, ActualizarDisponibilidadRequest r) {
        var c = camionRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Camión no existe"));

        var estado = estadoRepo.findById(r.idEstado())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estado inexistente"));

        if ("mantenimiento".equalsIgnoreCase(c.getEstado().getNombre())
                && "asignado".equalsIgnoreCase(estado.getNombre())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede asignar un camión en mantenimiento");
        }

        c.setDisponibilidad(r.disponibilidad());
        c.setEstado(estado);

        return c;
    }

    // ---------- NUEVO: listado con filtros + paginación ----------
    public List<Camion> list(String estado,
                             BigDecimal capPesoMin,
                             BigDecimal capVolMin,
                             int page,
                             int size) {
        var pageable = PageRequest.of(page, size);
        return camionRepo.buscarFiltrado(
                        (estado == null || estado.isBlank()) ? null : estado,
                        capPesoMin,
                        capVolMin,
                        pageable)
                .getContent();
    }
}
