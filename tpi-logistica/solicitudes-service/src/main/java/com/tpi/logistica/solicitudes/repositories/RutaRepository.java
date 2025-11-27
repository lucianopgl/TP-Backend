package com.tpi.logistica.solicitudes.repositories;

import com.tpi.logistica.solicitudes.domain.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RutaRepository extends JpaRepository<Ruta, Integer> {}

