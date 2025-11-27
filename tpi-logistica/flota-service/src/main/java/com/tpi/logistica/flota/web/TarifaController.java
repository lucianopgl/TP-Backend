package com.tpi.logistica.flota.web;

import com.tpi.logistica.flota.dto.mappers.TarifaMapper;
import com.tpi.logistica.flota.dto.requests.ActualizarTarifaRequest;
import com.tpi.logistica.flota.dto.requests.CrearTarifaRequest;
import com.tpi.logistica.flota.dto.responses.TarifaResponse;
import com.tpi.logistica.flota.service.TarifaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Importante
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/tarifas")
public class TarifaController {

    private final TarifaService service;

    public TarifaController(TarifaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<List<TarifaResponse>> listar() {
        var out = service.listar().stream().map(TarifaMapper::toResponse).toList();
        return ResponseEntity.ok(out);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("id") para evitar Runtime Error en Docker
    public ResponseEntity<TarifaResponse> getById(@PathVariable("id") Integer id) {
        var t = service.getById(id);
        return ResponseEntity.ok(TarifaMapper.toResponse(t));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<TarifaResponse> crear(@RequestBody @Valid CrearTarifaRequest req) {
        var t = service.crear(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(TarifaMapper.toResponse(t));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<TarifaResponse> actualizar(@PathVariable("id") Integer id,
                                                     @RequestBody @Valid ActualizarTarifaRequest req) {
        var t = service.actualizar(id, req);
        return ResponseEntity.ok(TarifaMapper.toResponse(t));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}