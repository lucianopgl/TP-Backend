package utnfc.isi.back.spring.geoapi.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Información de distancia entre dos ubicaciones")
public class DistanciaDTO {
    
    @Schema(description = "Ubicación de origen", example = "Buenos Aires, Argentina")
    private String origen;
    
    @Schema(description = "Ubicación de destino", example = "Córdoba, Argentina")
    private String destino;
    
    @Schema(description = "Distancia en kilómetros", example = "702.5")
    private double kilometros;
    
    @Schema(description = "Tiempo estimado de viaje", example = "7 horas 30 minutos")
    private String duracionTexto;
}
