// Tarifa.java
package com.tpi.logistica.flota.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tarifa", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tarifa_descripcion", columnNames = "descripcion")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_tarifa") //ESTO ESTA BIEN ACA??
    private Integer id;

    @Column(nullable = false, length = 120)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;
}
