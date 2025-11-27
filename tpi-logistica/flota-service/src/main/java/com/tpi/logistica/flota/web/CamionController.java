package com.tpi.logistica.flota.web;

import com.tpi.logistica.flota.dto.mappers.CamionMapper;
import com.tpi.logistica.flota.dto.requests.ActualizarDisponibilidadRequest;
import com.tpi.logistica.flota.dto.requests.CrearCamionRequest;
import com.tpi.logistica.flota.dto.responses.CamionResponse;
import com.tpi.logistica.flota.service.CamionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/camiones")
@Validated
public class CamionController {

    private final CamionService svc;

    public CamionController(CamionService svc) {
        this.svc = svc;
    }

    // Crear camión
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<CamionResponse> crear(@RequestBody @Valid CrearCamionRequest req) {
        var c = svc.crear(req);
        var body = CamionMapper.toResponse(c);
        return ResponseEntity
                .created(URI.create("/api/camiones/" + body.id()))
                .body(body);
    }

    // Listado con filtros opcionales + paginación
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<List<CamionResponse>> list(
            @RequestParam(value = "estado", required = false) String estado,
            @RequestParam(value = "capPesoMin", required = false) @DecimalMin("0.00") BigDecimal capPesoMin,
            @RequestParam(value = "capVolMin", required = false) @DecimalMin("0.00") BigDecimal capVolMin,
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(value = "size", defaultValue = "10") @Min(1) @Max(100) int size) {

        var result = svc.list(estado, capPesoMin, capVolMin, page, size)
                .stream().map(CamionMapper::toResponse).toList();
        return ResponseEntity.ok(result);
    }

    // Camiones elegibles por capacidad (y disponibles)
    @GetMapping("/elegibles")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<List<CamionResponse>> elegibles(
            @RequestParam(value = "peso") @DecimalMin("0.01") BigDecimal peso,
            @RequestParam(value = "volumen") @DecimalMin("0.01") BigDecimal volumen) {

        var list = svc.elegibles(peso, volumen)
                .stream().map(CamionMapper::toResponse).toList();
        return ResponseEntity.ok(list);
    }

    // Actualizar disponibilidad/estado
    @PatchMapping("/{id}/disponibilidad")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    public ResponseEntity<CamionResponse> disponibilidad(
            @PathVariable("id") Integer id,
            @RequestBody @Valid ActualizarDisponibilidadRequest req) {

        var c = svc.actualizarDisponibilidad(id, req);
        return ResponseEntity.ok(CamionMapper.toResponse(c));
    }
}