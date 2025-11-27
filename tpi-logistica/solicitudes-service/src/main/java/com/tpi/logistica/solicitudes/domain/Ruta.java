package com.tpi.logistica.solicitudes.domain;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity @Table(name = "RUTA")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Ruta {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ruta_id_seq")
    @SequenceGenerator(name = "ruta_id_seq", sequenceName = "ruta_id_seq", allocationSize = 1)
    @Column(name = "id_ruta")
    private Integer idRuta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_solicitud")
    private Solicitud solicitud;

    @Column(name = "cantTramos")
    private Integer cantTramos;

    @Column(name = "cantDepositos")
    private Integer cantDepositos;

    @OneToMany(mappedBy = "ruta", fetch = FetchType.LAZY)
    private List<Tramo> tramos;
}
