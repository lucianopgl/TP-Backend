package com.tpi.logistica.solicitudes.repositories;

import com.tpi.logistica.solicitudes.domain.Estado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoRepository extends JpaRepository<Estado, Integer> {
    Optional<Estado> findByNombre(String nombre);
}
