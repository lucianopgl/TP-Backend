package com.tpi.logistica.solicitudes.web;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tpi.logistica.solicitudes.service.SolicitudService;
import com.tpi.logistica.solicitudes.dto.solicitud.*;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.net.URI;

@RestController
@RequestMapping("/api/v1/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {

    private final SolicitudService solicitudService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody SolicitudCreateRequest request) {
        SolicitudResponse solicitud = solicitudService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(solicitud.idSolicitud())
            .toUri();
        return ResponseEntity.created(location).body(solicitud);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<List<SolicitudResponse>> listar() {
        return ResponseEntity.ok(solicitudService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    // FIX: Agregado ("id")
    public ResponseEntity<SolicitudResponse> obtener(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(solicitudService.obtener(id));
    }

    @PostMapping("/{id}/rutas/tentativas")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("id")
    public ResponseEntity<RutaTentativaResponse> calcularRutasTentativas(
            @PathVariable("id") Integer id,
            @Valid @RequestBody RutaTentativaRequest request) {
        return ResponseEntity.ok(solicitudService.calcularRutasTentativas(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    // FIX: Agregado ("id")
    public ResponseEntity<Void> eliminarSolicitud(@PathVariable("id") Integer id) {
        solicitudService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    // FIX: Agregado ("id")
    public ResponseEntity<String> obtenerEstado(@PathVariable("id") Integer id) {
        String estado = solicitudService.obtenerEstado(id);
        return ResponseEntity.ok(estado);
    }

    @PutMapping("/{id}/estado/{idEstado}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    // FIX: Agregado ("id") y ("idEstado")
    public ResponseEntity<SolicitudResponse> actualizarEstado(
            @PathVariable("id") Integer id,
            @PathVariable("idEstado") Integer idEstado) {
        return ResponseEntity.ok(solicitudService.actualizarEstado(id, idEstado));
    }

    @PutMapping("/{id}/asignar-ruta/{idRuta}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("id") y ("idRuta")
    public ResponseEntity<SolicitudResponse> asignarRuta(
            @PathVariable("id") Integer id,
            @PathVariable("idRuta") Integer idRuta) {

        SolicitudResponse response = solicitudService.asignarRuta(id, idRuta);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("id")
    public ResponseEntity<SolicitudResponse> cerrar(@PathVariable("id") Integer id) {
        SolicitudResponse response = solicitudService.cerrar(id);
        return ResponseEntity.ok(response);
    }
}