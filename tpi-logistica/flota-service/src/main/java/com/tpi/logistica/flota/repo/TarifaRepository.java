package com.tpi.logistica.flota.repo;

import com.tpi.logistica.flota.domain.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TarifaRepository extends JpaRepository<Tarifa, Integer> {
    boolean existsByDescripcionIgnoreCase(String descripcion);
}
