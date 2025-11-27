package com.tpi.logistica.solicitudes.repositories;

import com.tpi.logistica.solicitudes.domain.Tramo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TramoRepository extends JpaRepository<Tramo, Integer> {
    List<Tramo> findByRuta_IdRuta(Integer idRuta);
}
