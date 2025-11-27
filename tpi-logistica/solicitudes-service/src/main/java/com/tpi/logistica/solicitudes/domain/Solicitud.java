package com.tpi.logistica.solicitudes.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "SOLICITUD")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Solicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "solicitud_id_seq")
    @SequenceGenerator(name = "solicitud_id_seq", sequenceName = "solicitud_id_seq", allocationSize = 1)
    @Column(name = "id_solicitud")
    private Integer idSolicitud;

    @Column(name = "costo_estimado")
    private BigDecimal costoEstimado;

    @Column(name = "tiempo_estimado")
    private BigDecimal tiempoEstimado;

    @Column(name = "costo_final")
    private BigDecimal costoFinal;

    @Column(name = "tiempo_real")
    private BigDecimal tiempoReal;

    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "id_contenedor")
    private Integer idContenedor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estado", nullable = false)
    private Estado estado;

    @ManyToOne
    @JoinColumn(name = "id_ruta")
    private Ruta ruta;
}
