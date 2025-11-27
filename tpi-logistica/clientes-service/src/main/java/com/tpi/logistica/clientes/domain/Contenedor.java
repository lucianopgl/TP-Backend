package com.tpi.logistica.clientes.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Entidad Contenedor
 * Atributos: id_contenedor(PK), dni(FK), peso, volumen, id_estado(FK)
 * Multiplicidad: N CONTENEDORES : 1 CLIENTE
 * Multiplicidad: N CONTENEDORES : 1 ESTADO
 */
@Entity
@Table(name = "contenedores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contenedor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contenedor")
    private Integer idContenedor;
    
    @NotBlank(message = "El DNI del cliente es requerido")
    @Column(name = "dni", nullable = false)
    private String dni;
    
    @NotNull(message = "El peso es requerido")
    @Column(nullable = false)
    private Double peso;
    
    @NotNull(message = "El volumen es requerido")
    @Column(nullable = false)
    private Double volumen;
    
    @NotNull(message = "El estado es requerido")
    @Column(name = "id_estado", nullable = false)
    private Integer idEstado;
}
