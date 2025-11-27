package utnfc.isi.back.spring.geoapi.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import utnfc.isi.back.spring.geoapi.model.DistanciaDTO;

import org.springframework.beans.factory.annotation.Value;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;

@Service
@Profile("production")
@Slf4j
public class GeoService {
    
    @Value("${google.maps.apikey}")
    protected String apiKey;

    protected final RestClient restClient;
    
    @Autowired
    public GeoService(RestClient restClient) {
        this.restClient = restClient;
        this.apiKey = null; // Se inyecta por @Value
    }
    
    // Constructor para la clase mock
    protected GeoService(String apiKey, RestClient restClient) {
        this.apiKey = apiKey;
        this.restClient = restClient;
    }

    public DistanciaDTO calcularDistancia(String origen, String destino) {
        try {
            log.info("Calculando distancia de {} a {}", origen, destino);
            
            // Validar entrada
            if (origen == null || origen.trim().isEmpty()) {
                throw new IllegalArgumentException("El origen no puede estar vacío");
            }
            if (destino == null || destino.trim().isEmpty()) {
                throw new IllegalArgumentException("El destino no puede estar vacío");
            }

            // URL encode para manejar espacios y caracteres especiales
            String origenEncoded = URLEncoder.encode(origen.trim(), StandardCharsets.UTF_8);
            String destinoEncoded = URLEncoder.encode(destino.trim(), StandardCharsets.UTF_8);

            String url = "/distancematrix/json?origins=" + origenEncoded +
                        "&destinations=" + destinoEncoded +
                        "&units=metric&key=" + apiKey;

            ResponseEntity<String> response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .toEntity(String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            
            // Validar respuesta de Google Maps
            String status = root.path("status").asText();
            if (!"OK".equals(status)) {
                log.error("Error en Google Maps API: {}", status);
                throw new RuntimeException("Error de Google Maps: " + status);
            }

            JsonNode rows = root.path("rows");
            if (rows.isEmpty()) {
                throw new RuntimeException("No se encontraron resultados para la ruta");
            }

            JsonNode element = rows.get(0).path("elements").get(0);
            String elementStatus = element.path("status").asText();
            
            if (!"OK".equals(elementStatus)) {
                log.error("Error en elemento de ruta: {}", elementStatus);
                throw new RuntimeException("No se pudo calcular la ruta: " + elementStatus);
            }

            DistanciaDTO dto = new DistanciaDTO();
            dto.setOrigen(origen);
            dto.setDestino(destino);
            dto.setKilometros(element.path("distance").path("value").asDouble() / 1000);
            dto.setDuracionTexto(element.path("duration").path("text").asText());
            
            log.info("Distancia calculada: {} km", dto.getKilometros());
            return dto;
            
        } catch (RestClientException e) {
            log.error("Error al llamar a Google Maps API", e);
            throw new RuntimeException("Error al conectar con Google Maps: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error al procesar la respuesta de Google Maps", e);
            throw new RuntimeException("Error al calcular distancia: " + e.getMessage());
        }
    }
}
