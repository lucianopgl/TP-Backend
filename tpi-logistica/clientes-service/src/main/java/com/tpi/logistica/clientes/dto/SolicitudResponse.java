package com.tpi.logistica.clientes.dto;

/**
 * DTO para respuestas de solicitud de transporte
 * Consumido desde solicitudes-service
 */
public class SolicitudResponse {
    
    private Long id;
    private Long clienteId;
    private Long contenedorId;
    private String estado;  // Consumido directamente desde solicitudes-service
    private String descripcion;
    private String origen;
    private String destino;
    private Long fechaRegistro;
    private Double costoEstimado;
    private Long tiempoEstimadoHoras;
    
    // Constructores
    public SolicitudResponse() {}
    
    public SolicitudResponse(Long id, Long clienteId, Long contenedorId, 
                           String estado, String descripcion) {
        this.id = id;
        this.clienteId = clienteId;
        this.contenedorId = contenedorId;
        this.estado = estado;
        this.descripcion = descripcion;
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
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

    public Long getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Long fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Double getCostoEstimado() {
        return costoEstimado;
    }

    public void setCostoEstimado(Double costoEstimado) {
        this.costoEstimado = costoEstimado;
    }

    public Long getTiempoEstimadoHoras() {
        return tiempoEstimadoHoras;
    }

    public void setTiempoEstimadoHoras(Long tiempoEstimadoHoras) {
        this.tiempoEstimadoHoras = tiempoEstimadoHoras;
    }
}
