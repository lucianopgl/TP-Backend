package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.service.integration.FlotaIntegrationService;
import com.tpi.logistica.solicitudes.domain.Estado;
import com.tpi.logistica.solicitudes.domain.Ruta;
import com.tpi.logistica.solicitudes.domain.TipoTramo;
import com.tpi.logistica.solicitudes.domain.Tramo;
import com.tpi.logistica.solicitudes.dto.tramo.*;
import com.tpi.logistica.solicitudes.repositories.EstadoRepository;
import com.tpi.logistica.solicitudes.repositories.RutaRepository;
import com.tpi.logistica.solicitudes.repositories.TipoTramoRepository;
import com.tpi.logistica.solicitudes.repositories.TramoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class TramoServiceImpl implements TramoService {
    
    private static final Logger logger = LoggerFactory.getLogger(TramoServiceImpl.class);
    
    private final TramoRepository tramoRepository;
    private final EstadoRepository estadoRepository;
    private final TipoTramoRepository tipoTramoRepository;
    private final RutaRepository rutaRepository;
    private final FlotaIntegrationService flotaIntegrationService;

    public TramoServiceImpl(TramoRepository tramoRepository, 
                          EstadoRepository estadoRepository,
                          TipoTramoRepository tipoTramoRepository,
                          RutaRepository rutaRepository,
                          FlotaIntegrationService flotaIntegrationService) {
        this.tramoRepository = tramoRepository;
        this.estadoRepository = estadoRepository;
        this.tipoTramoRepository = tipoTramoRepository;
        this.rutaRepository = rutaRepository;
        this.flotaIntegrationService = flotaIntegrationService;
    }

    @Override
    @Transactional
    public TramoResponse crear(TramoCreateRequest request, Integer idRuta) {
        // Obtener tipo de tramo
        TipoTramo tipoTramo = tipoTramoRepository.findById(request.idTipoTramo())
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el tipo de tramo con id " + request.idTipoTramo()));
        
        // Obtener estado inicial (BORRADOR = 1)
        Estado estadoInicial = estadoRepository.findById(1)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado inicial"));
        
        // Obtener ruta si se proporcionó
        Ruta ruta = null;
        if (idRuta != null) {
            ruta = rutaRepository.findById(idRuta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la ruta con id " + idRuta));
        } else if (request.idRuta() != null) {
            ruta = rutaRepository.findById(request.idRuta())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la ruta con id " + request.idRuta()));
        }
        
        // Crear tramo
        Tramo tramo = Tramo.builder()
            .origen(request.origen())
            .destino(request.destino())
            .tipoTramo(tipoTramo)
            .estado(estadoInicial)
            .ruta(ruta)
            .build();
        
        tramo = tramoRepository.save(tramo);
        return mapTramoToResponse(tramo);
    }

    @Override
    @Transactional
    public TramoResponse asignarCamion(Integer id, AsignarCamionRequest request) {
        Tramo tramo = getTramo(id);
        
        // VALIDACIÓN: No se puede asignar un camión si ya tiene uno asignado
        if (tramo.getIdCamion() != null) {
            logger.warn("Intento de asignar camión {} al tramo {} que ya tiene camión {} asignado", 
                       request.idCamion(), id, tramo.getIdCamion());
            throw new IllegalStateException(
                "El tramo con ID " + id + " ya tiene un camión asignado (ID: " + tramo.getIdCamion() + ")");
        }
        
        // Validar que el camión existe y está disponible usando el servicio de integración
        logger.info("Validando disponibilidad del camión {} antes de asignar al tramo {}", request.idCamion(), id);
        
        boolean camionDisponible = flotaIntegrationService.validarCamionDisponible(request.idCamion());
        
        if (!camionDisponible) {
            logger.warn("El camión {} no está disponible o no existe", request.idCamion());
            throw new IllegalStateException("El camión con ID " + request.idCamion() + " no está disponible");
        }
        
        logger.info("Camión {} validado y disponible. Procediendo con asignación", request.idCamion());
        
        tramo.setIdCamion(request.idCamion());
        
        Estado nuevoEstado = estadoRepository.findById(2) // Estado ASIGNADO
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado ASIGNADO"));
        
        tramo.setEstado(nuevoEstado);
        
        // Actualizar el estado del camión en flota-service a EN_TRANSITO
        flotaIntegrationService.marcarCamionEnTransito(request.idCamion());
        
        return mapTramoToResponse(tramoRepository.save(tramo));
    }

    @Override
    @Transactional
    public TramoResponse iniciar(Integer id) {
        Tramo tramo = getTramo(id);
        
        // VALIDACIÓN: Solo se puede iniciar un tramo si tiene un camión asignado
        if (tramo.getIdCamion() == null) {
            logger.warn("Intento de iniciar tramo {} sin camión asignado", id);
            throw new IllegalStateException(
                "El tramo con ID " + id + " no puede iniciarse porque no tiene un camión asignado");
        }
        
        Estado nuevoEstado = estadoRepository.findById(3) // Estado EN_PROCESO
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado EN_PROCESO"));
        
        tramo.setEstado(nuevoEstado);
        tramo.setFechaHoraInicio(LocalDateTime.now());
        
        return mapTramoToResponse(tramoRepository.save(tramo));
    }

    @Override
    @Transactional
    public TramoResponse finalizar(Integer id, FinalizarTramoRequest request) {
        Tramo tramo = getTramo(id);
        
        // VALIDACIÓN: Solo se puede finalizar un tramo si fue iniciado (tiene fechaHoraInicio)
        if (tramo.getFechaHoraInicio() == null) {
            logger.warn("Intento de finalizar tramo {} que no ha sido iniciado", id);
            throw new IllegalStateException(
                "El tramo con ID " + id + " no puede finalizarse porque no ha sido iniciado");
        }
        
        Estado nuevoEstado = estadoRepository.findById(4) // Estado FINALIZADO
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado FINALIZADO"));
        
        tramo.setEstado(nuevoEstado);
        tramo.setFechaHoraFin(LocalDateTime.now());
        tramo.setCostoReal(request.costoReal());
        
        // Si el tramo tiene un camión asignado, liberar el camión
        if (tramo.getIdCamion() != null) {
            flotaIntegrationService.liberarCamion(tramo.getIdCamion());
        }
        
        return mapTramoToResponse(tramoRepository.save(tramo));
    }

    private Tramo getTramo(Integer id) {
        return tramoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el tramo con id " + id));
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