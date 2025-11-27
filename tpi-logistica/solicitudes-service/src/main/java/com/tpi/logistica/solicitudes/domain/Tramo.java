package com.tpi.logistica.solicitudes.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "TRAMO")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Tramo {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tramo_id_seq")
    @SequenceGenerator(name = "tramo_id_seq", sequenceName = "tramo_id_seq", allocationSize = 1)
    @Column(name = "id_tramo")
    private long idTramo;

    @Column(nullable = false, length = 100)
    private String origen;

    @Column(nullable = false, length = 100)
    private String destino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_tramo", nullable = false)
    private TipoTramo tipoTramo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estado", nullable = false)
    private Estado estado;

    @Column(name = "costoReal")
    private BigDecimal costoReal;

    @Column(name = "fechaHoraInicio")
    private LocalDateTime fechaHoraInicio;

    @Column(name = "fechaHoraFin")
    private LocalDateTime fechaHoraFin;

    @Column(name = "id_camion")
    private Integer idCamion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ruta")
    private Ruta ruta;
}
