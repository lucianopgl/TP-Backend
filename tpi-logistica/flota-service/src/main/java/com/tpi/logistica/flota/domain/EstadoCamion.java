// EstadoCamion.java
package com.tpi.logistica.flota.domain;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "estado_camion",
        uniqueConstraints = @UniqueConstraint(name="uk_estado_camion_nombre", columnNames = "nombre"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EstadoCamion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado")
    private Integer id;

    @Column(nullable = false, length = 40)
    private String nombre; // "disponible" | "asignado" | "mantenimiento"
}
