package com.tpi.logistica.flota.repo;

import com.tpi.logistica.flota.domain.Camion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface CamionRepository extends JpaRepository<Camion, Integer> {

    @Query("""
           select c from Camion c
           where c.disponibilidad = true
             and c.capacidadPeso   >= :peso
             and c.capacidadVolumen>= :volumen
           """)
    List<Camion> buscarElegibles(@Param("peso") BigDecimal peso, 
                                 @Param("volumen") BigDecimal volumen);

    // EL FIX ESTÁ AQUÍ ABAJO 👇 (cast(:estado as string))
    @Query("""
           select c from Camion c
           where (:estado is null or lower(c.estado.nombre) = lower(cast(:estado as string)))
             and (:capPesoMin is null or c.capacidadPeso    >= :capPesoMin)
             and (:capVolMin  is null or c.capacidadVolumen >= :capVolMin)
           """)
    Page<Camion> buscarFiltrado(@Param("estado") String estado,
                                @Param("capPesoMin") BigDecimal capPesoMin,
                                @Param("capVolMin") BigDecimal capVolMin,
                                Pageable pageable);
}