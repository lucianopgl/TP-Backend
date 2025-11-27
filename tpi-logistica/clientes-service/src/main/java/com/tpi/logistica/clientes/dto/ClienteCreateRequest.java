package com.tpi.logistica.clientes.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO para crear un nuevo Cliente
 * Atributos: dni, nombre, telefono
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteCreateRequest {
    
    @NotBlank(message = "El DNI es requerido")
    private String dni;
    
    @NotBlank(message = "El nombre es requerido")
    private String nombre;
    
    @NotBlank(message = "El teléfono es requerido")
    private String telefono;
}
