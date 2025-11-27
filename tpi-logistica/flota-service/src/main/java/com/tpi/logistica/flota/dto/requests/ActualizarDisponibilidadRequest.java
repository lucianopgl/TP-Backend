// requests/ActualizarDisponibilidadRequest.java
package com.tpi.logistica.flota.dto.requests;
import jakarta.validation.constraints.*;
public record ActualizarDisponibilidadRequest(@NotNull Boolean disponibilidad, @NotNull Integer idEstado) {}
