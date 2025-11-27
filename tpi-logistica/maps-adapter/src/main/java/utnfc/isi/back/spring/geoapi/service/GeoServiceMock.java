package utnfc.isi.back.spring.geoapi.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import utnfc.isi.back.spring.geoapi.model.DistanciaDTO;

import java.util.Map;

/**
 * Implementación MOCK del servicio de distancias para testing sin Google Maps API
 * Activo cuando el profile NO es "production"
 */
@Service
@Profile("!production")
@Slf4j
public class GeoServiceMock extends GeoService {

    // Distancias pre-calculadas entre ciudades argentinas comunes
    private static final Map<String, Double> DISTANCIAS_MOCK = Map.ofEntries(
        Map.entry("Buenos Aires-Córdoba", 702.0),
        Map.entry("Buenos Aires-Rosario", 299.0),
        Map.entry("Buenos Aires-Mendoza", 1037.0),
        Map.entry("Buenos Aires-Mar del Plata", 404.0),
        Map.entry("Córdoba-Rosario", 401.0),
        Map.entry("Córdoba-Mendoza", 595.0)
    );

    public GeoServiceMock() {
        super(null, null);
        log.warn("⚠️ MODO MOCK ACTIVO - Usando distancias simuladas (no Google Maps real)");
    }

    @Override
    public DistanciaDTO calcularDistancia(String origen, String destino) {
        log.info("🔧 MOCK: Calculando distancia de {} a {}", origen, destino);
        
        // Validar entrada
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("El origen no puede estar vacío");
        }
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("El destino no puede estar vacío");
        }

        // Normalizar nombres
        String origenNorm = normalizarCiudad(origen.trim());
        String destinoNorm = normalizarCiudad(destino.trim());
        
        // Buscar en ambas direcciones
        String key1 = origenNorm + "-" + destinoNorm;
        String key2 = destinoNorm + "-" + origenNorm;
        
        Double km = DISTANCIAS_MOCK.get(key1);
        if (km == null) {
            km = DISTANCIAS_MOCK.get(key2);
        }
        
        // Si no está en el mapa, calcular distancia aproximada (300-800 km)
        if (km == null) {
            km = 400.0 + (Math.random() * 400);
            log.info("Distancia no encontrada, usando valor estimado: {} km", km);
        }

        DistanciaDTO dto = new DistanciaDTO();
        dto.setOrigen(origen);
        dto.setDestino(destino);
        dto.setKilometros(km);
        dto.setDuracionTexto(calcularDuracion(km));
        
        log.info("✓ MOCK: Distancia calculada: {} km, Duración: {}", km, dto.getDuracionTexto());
        return dto;
    }

    private String normalizarCiudad(String ciudad) {
        return ciudad.replaceAll("(?i)(,\\s*Argentina|\\s*Argentina)", "")
                    .replaceAll("\\s+", " ")
                    .trim();
    }

    private String calcularDuracion(double km) {
        // Asume velocidad promedio de 90 km/h
        double horas = km / 90.0;
        int horasEnteras = (int) horas;
        int minutos = (int) ((horas - horasEnteras) * 60);
        
        if (horasEnteras == 0) {
            return minutos + " mins";
        } else if (minutos == 0) {
            return horasEnteras + " hora" + (horasEnteras > 1 ? "s" : "");
        } else {
            return horasEnteras + " hora" + (horasEnteras > 1 ? "s" : "") + " " + minutos + " mins";
        }
    }
}
