package com.tpi.logistica.clientes.dto;

import jakarta.validation.constraints.*;

public class SolicitudCreateRequest {
    
    @NotNull(message = "El ID del cliente es requerido")
    private Long clienteId;
    
    @NotNull(message = "El ID del contenedor es requerido")
    private Long contenedorId;
    
    @NotBlank(message = "La descripción es requerida")
    private String descripcion;
    
    @NotBlank(message = "El origen es requerido")
    private String origen;
    
    @NotBlank(message = "El destino es requerido")
    private String destino;
    
    private String comentarios;
    
    // Constructores
    public SolicitudCreateRequest() {}
    
    public SolicitudCreateRequest(Long clienteId, Long contenedorId, String descripcion, String origen, String destino) {
        this.clienteId = clienteId;
        this.contenedorId = contenedorId;
        this.descripcion = descripcion;
        this.origen = origen;
        this.destino = destino;
    }
    
    // Getters y Setters
    public Long getClienteId() {
        return clienteId;
    }
    
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }
    
    public Long getContenedorId() {
        return contenedorId;
    }
    
    public void setContenedorId(Long contenedorId) {
        this.contenedorId = contenedorId;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getOrigen() {
        return origen;
    }
    
    public void setOrigen(String origen) {
        this.origen = origen;
    }
    
    public String getDestino() {
        return destino;
    }
    
    public void setDestino(String destino) {
        this.destino = destino;
    }
    
    public String getComentarios() {
        return comentarios;
    }
    
    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }
}
