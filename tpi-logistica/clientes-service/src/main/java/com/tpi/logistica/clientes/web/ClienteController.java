package com.tpi.logistica.clientes.web;

import com.tpi.logistica.clientes.dto.ClienteCreateRequest;
import com.tpi.logistica.clientes.dto.ClienteResponse;
import com.tpi.logistica.clientes.dto.SolicitudCreateRequest;
import com.tpi.logistica.clientes.dto.SolicitudResponse;
import com.tpi.logistica.clientes.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ClienteController {
    
    @Autowired
    private ClienteService clienteService;
    
    /**
     * POST /api/clientes - Crear un nuevo cliente
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @PostMapping("/crear")
    public ResponseEntity<ClienteResponse> crearCliente(@Valid @RequestBody ClienteCreateRequest request) {
        ClienteResponse response = clienteService.crearCliente(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * GET /api/clientes - Listar todos los clientes
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listarClientes() {
        List<ClienteResponse> clientes = clienteService.listarClientes();
        return ResponseEntity.ok(clientes);
    }
    
    /**
     * GET /api/clientes/{dni} - Obtener cliente por DNI
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    @GetMapping("/{dni}")
    public ResponseEntity<ClienteResponse> obtenerClientePorDni(@PathVariable("dni") String dni) {
        Optional<ClienteResponse> cliente = clienteService.obtenerClientePorDni(dni);
        return cliente.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * PUT /api/clientes/{dni} - Actualizar cliente
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    @PutMapping("/{dni}")
    public ResponseEntity<ClienteResponse> actualizarCliente(@PathVariable("dni") String dni, 
                                                             @Valid @RequestBody ClienteCreateRequest request) {
        ClienteResponse response = clienteService.actualizarCliente(dni, request);
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
    
    /**
     * DELETE /api/clientes/{dni} - Eliminar cliente
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{dni}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable("dni") String dni) {
        boolean eliminado = clienteService.eliminarCliente(dni);
        if (eliminado) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
    
    /**
     * REQUERIMIENTO 1: POST /api/clientes/solicitud/nueva
     * Cliente registra una nueva solicitud de transporte
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    @PostMapping("/solicitud/nueva")
    public ResponseEntity<?> registrarNuevaSolicitud(@Valid @RequestBody SolicitudCreateRequest request) {
        try {
            SolicitudResponse response = clienteService.registrarNuevaSolicitud(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al registrar solicitud: " + e.getMessage()));
        }
    }

    /**
     * REQUERIMIENTO 2: GET /api/clientes/{dni}/solicitudes
     * Listar todas las solicitudes de un cliente específico
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    @GetMapping("/{dni}/solicitudes")
    public ResponseEntity<?> listarSolicitudesCliente(@PathVariable("dni") String dni) {
        try {
            List<SolicitudResponse> solicitudes = clienteService.listarSolicitudesCliente(dni);
            return ResponseEntity.ok(solicitudes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al obtener solicitudes: " + e.getMessage()));
        }
    }

    /**
     * REQUERIMIENTO 2: GET /api/clientes/{dni}/solicitudes/{solicitudId}
     * Obtener una solicitud específica de un cliente
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE')")
    @GetMapping("/{dni}/solicitudes/{solicitudId}")
    public ResponseEntity<?> obtenerSolicitudCliente(@PathVariable("dni") String dni, 
                                                     @PathVariable("solicitudId") Long solicitudId) {
        try {
            SolicitudResponse solicitud = clienteService.obtenerSolicitudCliente(dni, solicitudId);
            return ResponseEntity.ok(solicitud);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al obtener solicitud: " + e.getMessage()));
        }
    }

    /**
     * REQUERIMIENTO 2: GET /api/clientes/{dni}/solicitudes/{solicitudId}/estado
     * Obtener el estado actual de una solicitud específica
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    @GetMapping("/{dni}/solicitudes/{solicitudId}/estado")
    public ResponseEntity<?> obtenerEstadoSolicitud(@PathVariable("dni") String dni, 
                                                    @PathVariable("solicitudId") Long solicitudId) {
        try {
            Object estadoInfo = clienteService.obtenerEstadoSolicitud(dni, solicitudId);
            return ResponseEntity.ok(estadoInfo);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al obtener estado: " + e.getMessage()));
        }
    }
    
    /**
     * Clase auxiliar para respuestas de error
     */
    public static class ErrorResponse {
        private String mensaje;
        
        public ErrorResponse(String mensaje) {
            this.mensaje = mensaje;
        }
        
        public String getMensaje() {
            return mensaje;
        }
        
        public void setMensaje(String mensaje) {
            this.mensaje = mensaje;
        }
    }
}