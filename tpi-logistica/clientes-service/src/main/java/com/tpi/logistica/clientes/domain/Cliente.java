package com.tpi.logistica.clientes.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Entidad Cliente
 * Atributos: DNI(PK), nombre, telefono, id_contenedor(FK), id_solicitud(FK)
 * Multiplicidad: 1:N (1 CLIENTE -> N CONTENEDORES)
 */
@Entity
@Table(name = "clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {
    
    @Id
    @NotBlank(message = "El DNI es requerido")
    @Column(name = "dni", length = 50)
    private String dni;
    
    @NotBlank(message = "El nombre es requerido")
    @Column(nullable = false)
    private String nombre;
    
    @NotBlank(message = "El teléfono es requerido")
    @Column(nullable = false)
    private String telefono;
    
    @Column(name = "id_contenedor")
    private Integer idContenedor;
    
    @Column(name = "id_solicitud")
    private Integer idSolicitud;
}
