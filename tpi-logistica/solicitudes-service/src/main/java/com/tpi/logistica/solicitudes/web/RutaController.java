package com.tpi.logistica.solicitudes.web;

import com.tpi.logistica.solicitudes.domain.Ruta;
import com.tpi.logistica.solicitudes.dto.ruta.RutaResponse;
import com.tpi.logistica.solicitudes.dto.tramo.TramoCreateRequest;
import com.tpi.logistica.solicitudes.dto.tramo.TramoResponse;
import com.tpi.logistica.solicitudes.repositories.RutaRepository;
import com.tpi.logistica.solicitudes.service.RutaService;
import com.tpi.logistica.solicitudes.service.TramoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rutas")
public class RutaController {

    private final RutaRepository rutaRepository;
    private final RutaService rutaService;
    private final TramoService tramoService;

    public RutaController(RutaRepository rutaRepository, RutaService rutaService, TramoService tramoService) {
        this.rutaRepository = rutaRepository;
        this.rutaService = rutaService;
        this.tramoService = tramoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    public ResponseEntity<List<RutaResponse>> listar() {
        return ResponseEntity.ok(rutaService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    // FIX: Agregado ("id") para evitar errores en Docker
    public ResponseEntity<RutaResponse> obtener(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(rutaService.obtener(id));
    }

    @GetMapping("/{id}/tramos")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    // FIX: Agregado ("id")
    public ResponseEntity<List<TramoResponse>> listarTramos(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(rutaService.listarTramos(id));
    }

    @PostMapping("/{idRuta}/tramos")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    // FIX: Agregado ("idRuta")
    public ResponseEntity<TramoResponse> crearTramo(
            @PathVariable("idRuta") Integer idRuta,
            @RequestBody TramoCreateRequest request) {
        TramoResponse tramo = tramoService.crear(request, idRuta);
        return ResponseEntity.status(201).body(tramo);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<Ruta> crearRuta(@RequestBody Ruta ruta) {
        Ruta nuevaRuta = rutaRepository.save(ruta);
        return ResponseEntity.ok(nuevaRuta);
    }
}