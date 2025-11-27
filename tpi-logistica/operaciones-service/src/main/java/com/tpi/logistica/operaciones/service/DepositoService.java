package com.tpi.logistica.operaciones.service;

import com.tpi.logistica.operaciones.domain.Deposito;
import com.tpi.logistica.operaciones.repo.DepositoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DepositoService {

    private static final Logger logger = LoggerFactory.getLogger(DepositoService.class);

    @Autowired
    private DepositoRepository depositoRepository;

    public List<Deposito> findAll() {
        logger.info("Buscando todos los depósitos");
        return depositoRepository.findAll();
    }

    public Optional<Deposito> findById(Long id) {
        logger.info("Buscando depósito con ID: {}", id);
        return depositoRepository.findById(id);
    }

    public List<Deposito> findByCiudadId(Long idCiudad) {
        logger.info("Buscando depósitos de la ciudad con ID: {}", idCiudad);
        return depositoRepository.findByCiudadIdCiudad(idCiudad);
    }

    public Deposito save(Deposito deposito) {
        logger.info("Guardando nuevo depósito: {}", deposito.getNombre());
        return depositoRepository.save(deposito);
    }

    public Deposito update(Long id, Deposito depositoActualizado) {
        logger.info("Actualizando depósito con ID: {}", id);
        return depositoRepository.findById(id)
                .map(deposito -> {
                    deposito.setNombre(depositoActualizado.getNombre());
                    deposito.setDireccion(depositoActualizado.getDireccion());
                    deposito.setLatitud(depositoActualizado.getLatitud());
                    deposito.setLongitud(depositoActualizado.getLongitud());
                    deposito.setCiudad(depositoActualizado.getCiudad());
                    Deposito saved = depositoRepository.save(deposito);
                    logger.info("Depósito actualizado correctamente: {}", saved.getNombre());
                    return saved;
                })
                .orElseThrow(() -> {
                    logger.error("Depósito con ID {} no encontrado para actualizar", id);
                    return new RuntimeException("Depósito no encontrado con ID: " + id);
                });
    }

    public void deleteById(Long id) {
        logger.info("Eliminando depósito con ID: {}", id);
        if (!depositoRepository.existsById(id)) {
            logger.error("Depósito con ID {} no encontrado para eliminar", id);
            throw new RuntimeException("Depósito no encontrado con ID: " + id);
        }
        depositoRepository.deleteById(id);
        logger.info("Depósito con ID {} eliminado correctamente", id);
    }
}
