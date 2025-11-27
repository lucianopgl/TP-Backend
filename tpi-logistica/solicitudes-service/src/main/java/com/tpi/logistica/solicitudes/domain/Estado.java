package com.tpi.logistica.solicitudes.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "ESTADO")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Estado {
    @Id
    @Column(name = "id_estado")
    private long idEstado;

    @Column(nullable = false, length = 100)
    private String nombre;
}
