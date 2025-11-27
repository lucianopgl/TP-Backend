package com.tpi.logistica.operaciones.service;

import com.tpi.logistica.operaciones.domain.Ciudad;
import com.tpi.logistica.operaciones.repo.CiudadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CiudadService {

    private static final Logger logger = LoggerFactory.getLogger(CiudadService.class);

    @Autowired
    private CiudadRepository ciudadRepository;

    public List<Ciudad> findAll() {
        logger.info("Buscando todas las ciudades");
        return ciudadRepository.findAll();
    }

    public Optional<Ciudad> findById(Long id) {
        logger.info("Buscando ciudad con ID: {}", id);
        return ciudadRepository.findById(id);
    }

    public Ciudad save(Ciudad ciudad) {
        logger.info("Guardando nueva ciudad: {}", ciudad.getNombre());
        return ciudadRepository.save(ciudad);
    }

    public Ciudad update(Long id, Ciudad ciudadActualizada) {
        logger.info("Actualizando ciudad con ID: {}", id);
        return ciudadRepository.findById(id)
                .map(ciudad -> {
                    ciudad.setNombre(ciudadActualizada.getNombre());
                    Ciudad saved = ciudadRepository.save(ciudad);
                    logger.info("Ciudad actualizada correctamente: {}", saved.getNombre());
                    return saved;
                })
                .orElseThrow(() -> {
                    logger.error("Ciudad con ID {} no encontrada para actualizar", id);
                    return new RuntimeException("Ciudad no encontrada con ID: " + id);
                });
    }

    public void deleteById(Long id) {
        logger.info("Eliminando ciudad con ID: {}", id);
        if (!ciudadRepository.existsById(id)) {
            logger.error("Ciudad con ID {} no encontrada para eliminar", id);
            throw new RuntimeException("Ciudad no encontrada con ID: " + id);
        }
        ciudadRepository.deleteById(id);
        logger.info("Ciudad con ID {} eliminada correctamente", id);
    }
}
