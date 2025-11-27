package utnfc.isi.back.spring.geoapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import utnfc.isi.back.spring.geoapi.model.DistanciaDTO;
import utnfc.isi.back.spring.geoapi.service.GeoService;

@RestController
@RequestMapping("/api/distancia")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Distancias", description = "API para calcular distancias entre ubicaciones usando Google Maps")
public class GeoController {
    
    private final GeoService geoService;
    
    @GetMapping
    @Operation(
        summary = "Calcular distancia entre dos ubicaciones",
        description = "Calcula la distancia en kilómetros y la duración estimada entre un origen y destino usando Google Maps Distance Matrix API"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Distancia calculada exitosamente",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DistanciaDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Parámetros inválidos (origen o destino vacíos)"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error al calcular la distancia (problema con Google Maps API)"
        )
    })
    public ResponseEntity<?> obtenerDistancia(
            @Parameter(description = "Ubicación de origen (ciudad, dirección, coordenadas)", example = "Buenos Aires, Argentina", required = true)
            @RequestParam @NotBlank(message = "El origen no puede estar vacío") String origen,
            
            @Parameter(description = "Ubicación de destino (ciudad, dirección, coordenadas)", example = "Córdoba, Argentina", required = true)
            @RequestParam @NotBlank(message = "El destino no puede estar vacío") String destino) {
        
        try {
            log.info("Request para calcular distancia: {} -> {}", origen, destino);
            DistanciaDTO resultado = geoService.calcularDistancia(origen, destino);
            return ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetros inválidos: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error al calcular distancia", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al calcular distancia: " + e.getMessage());
        }
    }
}