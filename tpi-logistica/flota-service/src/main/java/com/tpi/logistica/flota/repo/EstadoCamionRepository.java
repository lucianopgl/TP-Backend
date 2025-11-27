package com.tpi.logistica.flota.repo;

import com.tpi.logistica.flota.domain.EstadoCamion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoCamionRepository extends JpaRepository<EstadoCamion, Integer> {
    Optional<EstadoCamion> findByNombreIgnoreCase(String nombre);
}
