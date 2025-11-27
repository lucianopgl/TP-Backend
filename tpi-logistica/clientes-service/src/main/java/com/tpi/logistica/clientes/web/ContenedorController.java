package com.tpi.logistica.clientes.web;

import com.tpi.logistica.clientes.domain.Contenedor;
import com.tpi.logistica.clientes.dto.ActualizarEstadoContenedorRequest;
import com.tpi.logistica.clientes.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Importante
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/contenedores")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ContenedorController {
    
    @Autowired
    private ClienteService clienteService;

    /**
     * POST /api/contenedores - Crear un nuevo contenedor
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    @PostMapping
    public ResponseEntity<Contenedor> crearContenedor(@Valid @RequestBody Contenedor contenedor,
                                                       @RequestParam("dni") String dni) { // <--- AQUÍ ESTABA EL ERROR
        try {
            clienteService.crearContenedor(dni, contenedor);
            return ResponseEntity.status(HttpStatus.CREATED).body(contenedor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * GET /api/contenedores/{id} - Obtener contenedor por ID
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    @GetMapping("/{id}")
    public ResponseEntity<Contenedor> obtenerContenedorPorId(@PathVariable("id") Integer id) {
        Optional<Contenedor> contenedor = clienteService.obtenerContenedorPorId(id);
        return contenedor.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * GET /api/contenedores/cliente/{dni} - Listar contenedores por cliente
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    @GetMapping("/cliente/{dni}")
    public ResponseEntity<List<Contenedor>> listarContenedoresPorCliente(@PathVariable("dni") String dni) {
        List<Contenedor> contenedores = clienteService.listarContenedoresPorCliente(dni);
        return ResponseEntity.ok(contenedores);
    }
    
    /**
     * GET /api/contenedores - Listar todos los contenedores
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @GetMapping
    public ResponseEntity<List<Contenedor>> listarTodosLosContenedores() {
        List<Contenedor> contenedores = clienteService.listarTodosLosContenedores();
        if (contenedores.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.ok(contenedores);
    }
    
    // ===================== NUEVOS ENDPOINTS SOLICITADOS =====================
    
    /**
     * GET /api/contenedores/dimensiones/{id_contenedor}
     * Obtiene peso y volumen de un contenedor para cálculo de restricción de camión
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'TRANSPORTISTA')")
    @GetMapping("/dimensiones/{idContenedor}")
    public ResponseEntity<Object> obtenerDimensionesContenedor(@PathVariable("idContenedor") Integer idContenedor) {
        Optional<Object> dimensiones = clienteService.obtenerDimensionesContenedor(idContenedor);
        return dimensiones.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * GET /api/contenedores/por-cliente/{idCliente}
     * Consulta a qué cliente corresponde un contenedor
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @GetMapping("/por-cliente/{idCliente}")
    public ResponseEntity<List<Contenedor>> obtenerContenedorPorCliente(@PathVariable("idCliente") String idCliente) {
        List<Contenedor> contenedores = clienteService.obtenerContenedorPorCliente(idCliente);
        if (contenedores.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(contenedores);
    }
    
    /**
     * GET /api/contenedores/en_deposito
     * Obtiene todos los contenedores que están en estado "EN_DEPOSITO"
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @GetMapping("/en_deposito")
    public ResponseEntity<List<Contenedor>> listarContenedoresEnDeposito() {
        List<Contenedor> contenedores = clienteService.listarContenedoresEnDeposito();
        if (contenedores.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.ok(contenedores);
    }
    
    /**
     * GET /api/contenedores/{id_contenedor}/estado
     * Consulta el estado de un contenedor asociado a un cliente
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    @GetMapping("/{idContenedor}/estado")
    public ResponseEntity<Object> obtenerEstadoContenedor(@PathVariable("idContenedor") Integer idContenedor) {
        Optional<Object> estado = clienteService.obtenerEstadoContenedor(idContenedor);
        return estado.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * PATCH /api/contenedores/estado/{id_contenedor}
     * Actualiza el estado (id_estado) de un contenedor
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @PatchMapping("/estado/{idContenedor}")
    public ResponseEntity<Object> actualizarEstadoContenedor(
            @PathVariable("idContenedor") Integer idContenedor,
            @Valid @RequestBody ActualizarEstadoContenedorRequest request) {
        try {
            boolean actualizado = clienteService.actualizarEstadoContenedor(idContenedor, request.getIdEstado());
            if (actualizado) {
                return ResponseEntity.ok(new Object() {
                    public String mensaje = "Estado actualizado correctamente";
                    public Integer idContenedor_res = idContenedor;
                    public Integer nuevoEstado = request.getIdEstado();
                });
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * DELETE /api/contenedores/borrar/{id_contenedor}
     * Elimina un contenedor
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/borrar/{idContenedor}")
    public ResponseEntity<Object> eliminarContenedor(@PathVariable("idContenedor") Integer idContenedor) {
        try {
            boolean eliminado = clienteService.eliminarContenedor(idContenedor);
            if (eliminado) {
                return ResponseEntity.ok(new Object() {
                    public String mensaje = "Contenedor eliminado correctamente";
                    public Integer idContenedor_eliminado = idContenedor;
                });
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * GET /api/contenedores/pendientes
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @GetMapping("/pendientes")
    // CORRECCIÓN: Agregamos value = "dni" dentro de RequestParam
    public ResponseEntity<List<com.tpi.logistica.clientes.dto.ContenedorPendienteResponse>> listarContenedoresPendientes(
            @RequestParam(value = "dni", required = false) String dni) {
        
        List<com.tpi.logistica.clientes.dto.ContenedorPendienteResponse> contenedores = 
                clienteService.listarContenedoresPendientes(dni);
        
        if (contenedores.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        
        return ResponseEntity.ok(contenedores);
    }
}