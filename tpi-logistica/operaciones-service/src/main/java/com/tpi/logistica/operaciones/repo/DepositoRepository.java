package com.tpi.logistica.operaciones.repo;

import com.tpi.logistica.operaciones.domain.Deposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepositoRepository extends JpaRepository<Deposito, Long> {
    List<Deposito> findByCiudadIdCiudad(Long idCiudad);
}
