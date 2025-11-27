package com.tpi.logistica.operaciones.web;

import com.tpi.logistica.operaciones.domain.Ciudad;
import com.tpi.logistica.operaciones.domain.Deposito;
import com.tpi.logistica.operaciones.dto.mappers.DepositoMapper;
import com.tpi.logistica.operaciones.dto.requests.CrearDepositoRequest;
import com.tpi.logistica.operaciones.dto.responses.DepositoResponse;
import com.tpi.logistica.operaciones.service.CiudadService;
import com.tpi.logistica.operaciones.service.DepositoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Import agregado
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/depositos")
@Tag(name = "Depósitos", description = "API para gestión de depósitos logísticos")
public class DepositoController {

    private static final Logger logger = LoggerFactory.getLogger(DepositoController.class);

    @Autowired
    private DepositoService depositoService;

    @Autowired
    private CiudadService ciudadService;

    @Autowired
    private DepositoMapper depositoMapper;

    @Operation(summary = "Listar todos los depósitos")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public ResponseEntity<List<DepositoResponse>> listarDepositos() {
        logger.info("GET /api/v1/depositos - Listar todos los depósitos");
        List<DepositoResponse> depositos = depositoService.findAll()
                .stream()
                .map(depositoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(depositos);
    }

    @Operation(summary = "Obtener un depósito por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    // FIX: Agregado ("id")
    public ResponseEntity<DepositoResponse> obtenerDeposito(@PathVariable("id") Long id) {
        logger.info("GET /api/v1/depositos/{} - Obtener depósito", id);
        return depositoService.findById(id)
                .map(depositoMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar depósitos de una ciudad específica")
    @GetMapping("/ciudad/{idCiudad}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    // FIX: Agregado ("idCiudad")
    public ResponseEntity<List<DepositoResponse>> listarDepositosPorCiudad(@PathVariable("idCiudad") Long idCiudad) {
        logger.info("GET /api/v1/depositos/ciudad/{} - Listar depósitos por ciudad", idCiudad);
        List<DepositoResponse> depositos = depositoService.findByCiudadId(idCiudad)
                .stream()
                .map(depositoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(depositos);
    }

    @Operation(summary = "Crear un nuevo depósito")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<DepositoResponse> crearDeposito(@Valid @RequestBody CrearDepositoRequest request) {
        logger.info("POST /api/v1/depositos - Crear depósito: {}", request.getNombre());
        
        // Buscar la ciudad por ID
        Ciudad ciudad = ciudadService.findById(request.getIdCiudad())
                .orElseThrow(() -> new RuntimeException("Ciudad no encontrada con ID: " + request.getIdCiudad()));
        
        // Convertir request a entidad
        Deposito deposito = depositoMapper.toEntity(request, ciudad);
        
        // Guardar y mapear a response
        Deposito nuevoDeposito = depositoService.save(deposito);
        DepositoResponse response = depositoMapper.toResponse(nuevoDeposito);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Actualizar un depósito")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("id")
    public ResponseEntity<DepositoResponse> actualizarDeposito(@PathVariable("id") Long id, @Valid @RequestBody CrearDepositoRequest request) {
        logger.info("PUT /api/v1/depositos/{} - Actualizar depósito", id);
        
        // Buscar la ciudad por ID
        Ciudad ciudad = ciudadService.findById(request.getIdCiudad())
                .orElseThrow(() -> new RuntimeException("Ciudad no encontrada con ID: " + request.getIdCiudad()));
        
        // Convertir request a entidad
        Deposito deposito = depositoMapper.toEntity(request, ciudad);
        
        // Actualizar y mapear a response
        Deposito depositoActualizado = depositoService.update(id, deposito);
        DepositoResponse response = depositoMapper.toResponse(depositoActualizado);
        
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Eliminar un depósito")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    // FIX: Agregado ("id")
    public ResponseEntity<Void> eliminarDeposito(@PathVariable("id") Long id) {
        logger.info("DELETE /api/v1/depositos/{} - Eliminar depósito", id);
        depositoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}