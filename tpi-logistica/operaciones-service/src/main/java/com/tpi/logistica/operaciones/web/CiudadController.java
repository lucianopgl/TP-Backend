package com.tpi.logistica.operaciones.web;

import com.tpi.logistica.operaciones.domain.Ciudad;
import com.tpi.logistica.operaciones.dto.mappers.CiudadMapper;
import com.tpi.logistica.operaciones.dto.requests.CrearCiudadRequest;
import com.tpi.logistica.operaciones.dto.responses.CiudadResponse;
import com.tpi.logistica.operaciones.service.CiudadService;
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
@RequestMapping("/api/v1/ciudades")
@Tag(name = "Ciudades", description = "API para gestión de ciudades")
public class CiudadController {

    private static final Logger logger = LoggerFactory.getLogger(CiudadController.class);

    @Autowired
    private CiudadService ciudadService;

    @Autowired
    private CiudadMapper ciudadMapper;

    @Operation(summary = "Listar todas las ciudades")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public ResponseEntity<List<CiudadResponse>> listarCiudades() {
        logger.info("GET /api/v1/ciudades - Listar todas las ciudades");
        List<CiudadResponse> ciudades = ciudadService.findAll()
                .stream()
                .map(ciudadMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ciudades);
    }

    @Operation(summary = "Obtener una ciudad por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    // FIX: Agregado ("id")
    public ResponseEntity<CiudadResponse> obtenerCiudad(@PathVariable("id") Long id) {
        logger.info("GET /api/v1/ciudades/{} - Obtener ciudad", id);
        return ciudadService.findById(id)
                .map(ciudadMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear una nueva ciudad")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<CiudadResponse> crearCiudad(@Valid @RequestBody CrearCiudadRequest request) {
        logger.info("POST /api/v1/ciudades - Crear ciudad: {}", request.getNombre());
        Ciudad ciudad = ciudadMapper.toEntity(request);
        Ciudad nuevaCiudad = ciudadService.save(ciudad);
        CiudadResponse response = ciudadMapper.toResponse(nuevaCiudad);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Actualizar una ciudad")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("id")
    public ResponseEntity<CiudadResponse> actualizarCiudad(@PathVariable("id") Long id, @Valid @RequestBody CrearCiudadRequest request) {
        logger.info("PUT /api/v1/ciudades/{} - Actualizar ciudad", id);
        Ciudad ciudad = ciudadMapper.toEntity(request);
        Ciudad ciudadActualizada = ciudadService.update(id, ciudad);
        CiudadResponse response = ciudadMapper.toResponse(ciudadActualizada);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Eliminar una ciudad")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    // FIX: Agregado ("id")
    public ResponseEntity<Void> eliminarCiudad(@PathVariable("id") Long id) {
        logger.info("DELETE /api/v1/ciudades/{} - Eliminar ciudad", id);
        ciudadService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}