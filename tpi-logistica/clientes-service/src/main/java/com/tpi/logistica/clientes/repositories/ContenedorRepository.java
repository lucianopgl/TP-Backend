package com.tpi.logistica.clientes.repositories;

import com.tpi.logistica.clientes.domain.Contenedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContenedorRepository extends JpaRepository<Contenedor, Integer> {
    List<Contenedor> findByDni(String dni);
    
    /**
     * Busca contenedores pendientes (NO entregados = estado != 3)
     * RF09 - Consultar Contenedores Pendientes
     */
    @Query("SELECT c FROM Contenedor c WHERE c.idEstado != 3")
    List<Contenedor> findContenedoresPendientes();
    
    /**
     * Busca contenedores pendientes por DNI de cliente
     */
    @Query("SELECT c FROM Contenedor c WHERE c.idEstado != 3 AND c.dni = :dni")
    List<Contenedor> findContenedoresPendientesByDni(@Param("dni") String dni);
}
