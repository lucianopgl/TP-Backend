package com.tpi.logistica.clientes.dto;

import lombok.*;

/**
 * DTO para respuestas de Cliente
 * Atributos: dni(PK), nombre, telefono, idContenedor, idSolicitud
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponse {
    
    private String dni;
    private String nombre;
    private String telefono;
    private Integer idContenedor;
    private Integer idSolicitud;
}
