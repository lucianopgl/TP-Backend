// requests/CrearCamionRequest.java
package com.tpi.logistica.flota.dto.requests;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CrearCamionRequest(
        @NotBlank(message = "Nombre obligatorio") String nombreTransportista,
        @Pattern(regexp="\\d{7,15}", message="Teléfono numérico de 7 a 15 dígitos") String telefono,
        @DecimalMin(value="0.01", message="capacidadPeso > 0") BigDecimal capacidadPeso,
        @DecimalMin(value="0.01", message="capacidadVolumen > 0") BigDecimal capacidadVolumen,
        @DecimalMin(value="0.01", message="costo > 0") BigDecimal costo,
        @NotNull(message="idTarifa es obligatorio") Integer idTarifa
) {}
