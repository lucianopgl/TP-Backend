// Camion.java
package com.tpi.logistica.flota.domain;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Table(name="camion")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Camion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_camion") private Integer id;

    @Column(name="nombre_transportista", nullable=false, length=120) private String nombreTransportista;
    @Column(length=30) private String telefono;

    @Column(name="capacidad_peso", nullable=false, precision=10, scale=2)  private BigDecimal capacidadPeso;
    @Column(name="capacidad_volumen", nullable=false, precision=10, scale=2) private BigDecimal capacidadVolumen;

    @Column(nullable=false) @Builder.Default private Boolean disponibilidad = Boolean.TRUE;

    // costo base por km
    @Column(nullable=false, precision=10, scale=2) private BigDecimal costo;

    @ManyToOne(optional=false) @JoinColumn(name="id_tarifa",
            foreignKey=@ForeignKey(name="fk_camion_tarifa"))
    private Tarifa tarifa;

    @ManyToOne(optional=false, fetch = FetchType.LAZY) @JoinColumn(name="id_estado", nullable = false,
            foreignKey=@ForeignKey(name="fk_camion_estado"))
    private EstadoCamion estado;
}
