package com.tpi.logistica.operaciones.repo;

import com.tpi.logistica.operaciones.domain.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para la entidad Ciudad.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface CiudadRepository extends JpaRepository<Ciudad, Long> {
    // Los métodos básicos (findAll, findById, save, delete) están heredados de JpaRepository
    // Aquí se pueden agregar consultas personalizadas si es necesario
}
