package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.domain.Estado;
import com.tpi.logistica.solicitudes.domain.Ruta;
import com.tpi.logistica.solicitudes.domain.Solicitud;
import com.tpi.logistica.solicitudes.dto.solicitud.*;
import com.tpi.logistica.solicitudes.repositories.EstadoRepository;
import com.tpi.logistica.solicitudes.repositories.RutaRepository;
import com.tpi.logistica.solicitudes.repositories.SolicitudRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import com.tpi.logistica.solicitudes.dto.ruta.RutaResumenDto;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SolicitudServiceImpl implements SolicitudService {
    
    private final SolicitudRepository solicitudRepository;
    private final EstadoRepository estadoRepository;
    private final RutaRepository rutaRepository;
    private final RutaTentativaService rutaTentativaService;
    private final com.tpi.logistica.solicitudes.repositories.TramoRepository tramoRepository;

    public SolicitudServiceImpl(SolicitudRepository solicitudRepository,
                                EstadoRepository estadoRepository, 
                                RutaRepository rutaRepository,
                                RutaTentativaService rutaTentativaService,
                                com.tpi.logistica.solicitudes.repositories.TramoRepository tramoRepository) {
        this.solicitudRepository = solicitudRepository;
        this.estadoRepository = estadoRepository;
        this.rutaRepository = rutaRepository;
        this.rutaTentativaService = rutaTentativaService;
        this.tramoRepository = tramoRepository;
    }

    @Override
    @Transactional
    public SolicitudResponse crear(SolicitudCreateRequest request) {
        Estado estadoInicial = estadoRepository.findById(1) // Estado CREADA
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado inicial"));

        Solicitud solicitud = Solicitud.builder()
                .idCliente(request.idCliente())
                .idContenedor(request.idContenedor())
                .costoEstimado(request.costoEstimado())
                .tiempoEstimado(request.tiempoEstimado())
                .costoFinal(request.costoFinal())
                .tiempoReal(request.tiempoReal())
                .estado(estadoInicial)
                .ruta(request.ruta())
                .build();
        solicitud = solicitudRepository.save(solicitud);
        return mapSolicitudToResponse(solicitud);
    }

    @Override
    public List<SolicitudResponse> listar() {
        return solicitudRepository.findAll().stream()
            .map(this::mapSolicitudToResponse)
            .toList();
    }

    @Override
    public SolicitudResponse obtener(Integer id) {
        return mapSolicitudToResponse(getSolicitud(id));
    }

    @Override
    public RutaTentativaResponse calcularRutasTentativas(Integer id, RutaTentativaRequest request) {
        // Validar que la solicitud existe
        Solicitud solicitud = getSolicitud(id);
        
        // Calcular la ruta tentativa con tramos, tiempos y costos
        return rutaTentativaService.calcularRutaTentativa(id, request);
    }

    @Override
    @Transactional
    public SolicitudResponse actualizarEstado(Integer id, Integer idEstado) {
        Solicitud solicitud = getSolicitud(id);
        Estado nuevoEstado = estadoRepository.findById(idEstado)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado con id " + idEstado));
        solicitud.setEstado(nuevoEstado);
        return mapSolicitudToResponse(solicitudRepository.save(solicitud));
    }

    private Solicitud getSolicitud(Integer id) {
        return solicitudRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró la solicitud con id " + id));
    }

    private SolicitudResponse mapSolicitudToResponse(Solicitud solicitud) {
        RutaResumenDto rutaResumen = null;
        if (solicitud.getRuta() != null) {
            rutaResumen = new RutaResumenDto(
                solicitud.getRuta().getIdRuta(),
                solicitud.getRuta().getCantTramos(),
                solicitud.getRuta().getCantDepositos());
        }
        return new SolicitudResponse(
                    solicitud.getIdSolicitud(),
                    solicitud.getIdCliente(),
                    solicitud.getIdContenedor(),
                    solicitud.getCostoEstimado(),
                    solicitud.getTiempoEstimado(),
                    solicitud.getCostoFinal(),
                    solicitud.getTiempoReal(),
                    solicitud.getEstado().getNombre(),
                    rutaResumen);
    }

    @Override
    @Transactional
    public SolicitudResponse cerrar(Integer id) {
        Solicitud solicitud = getSolicitud(id);
        
        // RF08 - Calcular Costo Total de Traslado
        java.math.BigDecimal costoTotal = calcularCostoTotal(solicitud);
        solicitud.setCostoFinal(costoTotal);
        
        // Cambiar estado a ENTREGADA
        Estado estadoCerrado = estadoRepository.findByNombre("ENTREGADA")
                .orElseThrow(() -> new EntityNotFoundException("Estado 'ENTREGADA' no encontrado"));
        solicitud.setEstado(estadoCerrado);
        
        solicitudRepository.save(solicitud);
        return mapSolicitudToResponse(solicitud);
    }
    
    /**
     * RF08 - Calcula el costo total de la solicitud sumando:
     * 1. Costo real de todos los tramos (costoReal)
     * 2. Costo por estadía en depósitos (tiempo en depósito × tarifa por hora)
     */
    private java.math.BigDecimal calcularCostoTotal(Solicitud solicitud) {
        // Tarifa por hora de estadía en depósito (ejemplo: $5.00 por hora)
        final java.math.BigDecimal TARIFA_ESTADIA_POR_HORA = new java.math.BigDecimal("5.00");
        
        if (solicitud.getRuta() == null) {
            // Si no hay ruta asignada, el costo final es 0
            return java.math.BigDecimal.ZERO;
        }
        
        // Obtener todos los tramos de la ruta
        List<com.tpi.logistica.solicitudes.domain.Tramo> tramos = 
                tramoRepository.findByRuta_IdRuta(solicitud.getRuta().getIdRuta());
        
        java.math.BigDecimal costoTotal = java.math.BigDecimal.ZERO;
        
        for (com.tpi.logistica.solicitudes.domain.Tramo tramo : tramos) {
            // Sumar el costo real del tramo
            if (tramo.getCostoReal() != null) {
                costoTotal = costoTotal.add(tramo.getCostoReal());
            }
            
            // Si es un tramo de DEPOSITO, calcular costo por estadía
            if (tramo.getTipoTramo() != null && 
                "DEPOSITO".equalsIgnoreCase(tramo.getTipoTramo().getNombre())) {
                
                if (tramo.getFechaHoraInicio() != null && tramo.getFechaHoraFin() != null) {
                    // Calcular tiempo de estadía en horas
                    long minutos = java.time.Duration.between(
                            tramo.getFechaHoraInicio(), 
                            tramo.getFechaHoraFin()
                    ).toMinutes();
                    
                    java.math.BigDecimal horasEstadia = new java.math.BigDecimal(minutos)
                            .divide(new java.math.BigDecimal("60"), 2, java.math.RoundingMode.HALF_UP);
                    
                    java.math.BigDecimal costoEstadia = horasEstadia.multiply(TARIFA_ESTADIA_POR_HORA);
                    costoTotal = costoTotal.add(costoEstadia);
                }
            }
        }
        
        return costoTotal;
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la solicitud con id " + id));

        solicitudRepository.delete(solicitud);
    }
    @Override
    public String obtenerEstado(Integer id) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la solicitud con id " + id));
        return solicitud.getEstado().getNombre();
    }

    @Override
    @Transactional
    public SolicitudResponse asignarRuta(Integer idSolicitud, Integer idRuta) {
        // Obtener la solicitud existente
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la solicitud con id " + idSolicitud));
        Ruta ruta = rutaRepository.findById(idRuta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la ruta con id " + idRuta));
        Estado estadoEnProceso = estadoRepository.findByNombre("PROGRAMADA")
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado 'PROGRAMADA'"));
        solicitud.setRuta(ruta);
        solicitud.setEstado(estadoEnProceso);

        solicitudRepository.save(solicitud);
        return mapSolicitudToResponse(solicitud);
    }

}