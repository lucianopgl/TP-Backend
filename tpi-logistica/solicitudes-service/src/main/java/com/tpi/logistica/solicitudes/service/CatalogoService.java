package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.dto.catalogo.*;
import java.util.List;

public interface CatalogoService {
    List<EstadoDto> listarEstados();
    List<TipoTramoDto> listarTiposTramo();
}