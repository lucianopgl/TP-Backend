package com.tpi.logistica.solicitudes.repositories;

import com.tpi.logistica.solicitudes.domain.TipoTramo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoTramoRepository extends JpaRepository<TipoTramo, Integer> {
    boolean existsByNombre(String nombre);
}
