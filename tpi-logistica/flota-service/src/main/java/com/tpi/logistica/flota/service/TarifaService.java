package com.tpi.logistica.flota.service;

import com.tpi.logistica.flota.domain.Tarifa;
import com.tpi.logistica.flota.dto.requests.ActualizarTarifaRequest;
import com.tpi.logistica.flota.dto.requests.CrearTarifaRequest;
import com.tpi.logistica.flota.repo.TarifaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TarifaService {

    private final TarifaRepository repo;

    public TarifaService(TarifaRepository repo) { this.repo = repo; }

    public List<Tarifa> listar() {
        return repo.findAll();
    }

    public Tarifa getById(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa no encontrada"));
    }

    public Tarifa crear(CrearTarifaRequest r) {
        if (repo.existsByDescripcionIgnoreCase(r.descripcion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Descripcion de tarifa duplicada");
        }
        var t = Tarifa.builder()
                .descripcion(r.descripcion().trim())
                .valor(r.valor())
                .build();
        return repo.save(t);
    }

    public Tarifa actualizar(Integer id, ActualizarTarifaRequest r) {
        var t = getById(id);
        // si cambia la descripción, validar duplicado
        var nuevaDesc = r.descripcion().trim();
        if (!t.getDescripcion().equalsIgnoreCase(nuevaDesc)
                && repo.existsByDescripcionIgnoreCase(nuevaDesc)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Descripcion de tarifa duplicada");
        }
        t.setDescripcion(nuevaDesc);
        t.setValor(r.valor());
        return repo.save(t);
    }

    public void eliminar(Integer id) {
        var t = getById(id);
        // Si querés, acá validar uso en Camion y bloquear con 409
        repo.delete(t);
    }
}
