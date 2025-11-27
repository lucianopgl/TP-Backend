package com.tpi.logistica.solicitudes.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "TIPO_TRAMO")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TipoTramo {
    @Id
    @Column(name = "id_tipo_tramo")
    private long idTipoTramo;

    @Column(nullable = false, length = 100)
    private String nombre;
}
