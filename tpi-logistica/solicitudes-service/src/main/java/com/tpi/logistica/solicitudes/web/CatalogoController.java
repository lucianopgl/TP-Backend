package com.tpi.logistica.solicitudes.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Importante
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tpi.logistica.solicitudes.dto.catalogo.EstadoDto;
import com.tpi.logistica.solicitudes.dto.catalogo.TipoTramoDto;
import com.tpi.logistica.solicitudes.service.CatalogoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/catalogo")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    @GetMapping("/estados")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public ResponseEntity<List<EstadoDto>> listarEstados() {
        return ResponseEntity.ok(catalogoService.listarEstados());
    }

    @GetMapping("/tipos-tramo")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public ResponseEntity<List<TipoTramoDto>> listarTiposTramo() {
        return ResponseEntity.ok(catalogoService.listarTiposTramo());
    }
}