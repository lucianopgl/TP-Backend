package com.tpi.logistica.solicitudes.web;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Importante
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tpi.logistica.solicitudes.dto.tramo.AsignarCamionRequest;
import com.tpi.logistica.solicitudes.dto.tramo.FinalizarTramoRequest;
import com.tpi.logistica.solicitudes.dto.tramo.TramoCreateRequest;
import com.tpi.logistica.solicitudes.dto.tramo.TramoResponse;
import com.tpi.logistica.solicitudes.service.TramoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/tramos")
@RequiredArgsConstructor
public class TramoController {

    private final TramoService tramoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<TramoResponse> crear(@RequestBody TramoCreateRequest request) {
        TramoResponse tramo = tramoService.crear(request, request.idRuta());
        return ResponseEntity.status(201).body(tramo);
    }

    @PutMapping("/{id}/asignar-camion/{idCamion}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("id") y ("idCamion")
    public ResponseEntity<TramoResponse> asignarCamion(
            @PathVariable("id") Integer id,
            @PathVariable("idCamion") Integer idCamion) {
        AsignarCamionRequest request = new AsignarCamionRequest(idCamion);
        return ResponseEntity.ok(tramoService.asignarCamion(id, request));
    }

    @PutMapping("/{id}/iniciar")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    // FIX: Agregado ("id")
    public ResponseEntity<TramoResponse> iniciar(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(tramoService.iniciar(id));
    }

    @PutMapping("/{id}/finalizar")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    // FIX: Agregado ("id")
    public ResponseEntity<TramoResponse> finalizar(
            @PathVariable("id") Integer id,
            @RequestBody(required = false) FinalizarTramoRequest request) {
        return ResponseEntity.ok(tramoService.finalizar(id, request));
    }
}