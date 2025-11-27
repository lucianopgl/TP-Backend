package com.tpi.logistica.solicitudes.service;

import com.tpi.logistica.solicitudes.client.OperacionesHttpClient.DepositoResponse;
import com.tpi.logistica.solicitudes.dto.solicitud.RutaTentativaRequest;
import com.tpi.logistica.solicitudes.dto.solicitud.RutaTentativaResponse;
import com.tpi.logistica.solicitudes.dto.tramo.TramoTentativoDto;
import com.tpi.logistica.solicitudes.service.integration.ClientesIntegrationService;
import com.tpi.logistica.solicitudes.service.integration.MapsIntegrationService;
import com.tpi.logistica.solicitudes.service.integration.OperacionesIntegrationService;
import com.tpi.logistica.solicitudes.service.integration.ClientesIntegrationService.DimensionesContenedor;
import com.tpi.logistica.solicitudes.service.integration.MapsIntegrationService.DatosViaje;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para cálculo de rutas tentativas
 * Calcula tramos sugeridos, tiempos y costos estimados
 */
@Service
public class RutaTentativaService {
    
    private static final Logger logger = LoggerFactory.getLogger(RutaTentativaService.class);
    
    // Tarifas base (en una implementación real, estas deberían venir de la BD o configuración)
    private static final BigDecimal TARIFA_POR_KM = new BigDecimal("2.50");
    private static final BigDecimal TARIFA_POR_KG = new BigDecimal("0.05");
    private static final BigDecimal TARIFA_POR_M3 = new BigDecimal("10.00");
    
    private final MapsIntegrationService mapsIntegrationService;
    private final OperacionesIntegrationService operacionesIntegrationService;
    private final ClientesIntegrationService clientesIntegrationService;
    
    public RutaTentativaService(MapsIntegrationService mapsIntegrationService,
                               OperacionesIntegrationService operacionesIntegrationService,
                               ClientesIntegrationService clientesIntegrationService) {
        this.mapsIntegrationService = mapsIntegrationService;
        this.operacionesIntegrationService = operacionesIntegrationService;
        this.clientesIntegrationService = clientesIntegrationService;
    }
    
    /**
     * Calcula una ruta tentativa con tramos sugeridos
     */
    public RutaTentativaResponse calcularRutaTentativa(Integer idSolicitud, RutaTentativaRequest request) {
        logger.info("Calculando ruta tentativa para solicitud {} desde {} hasta {}", 
                   idSolicitud, request.origen(), request.destino());
        
        // 1. Validar que el contenedor existe y obtener sus dimensiones
        DimensionesContenedor dimensiones = clientesIntegrationService.obtenerDimensionesContenedor(request.idContenedor());
        logger.info("Contenedor {}: peso={}kg, volumen={}m³", 
                   request.idContenedor(), dimensiones.peso(), dimensiones.volumen());
        
        // 2. Obtener depósitos disponibles (en una implementación real, se buscarían los más cercanos)
        List<DepositoResponse> depositos = operacionesIntegrationService.listarDepositos();
        logger.info("Se encontraron {} depósitos disponibles", depositos.size());
        
        // 3. Calcular tramos sugeridos
        List<TramoTentativoDto> tramos = new ArrayList<>();
        BigDecimal distanciaTotal = BigDecimal.ZERO;
        BigDecimal tiempoTotal = BigDecimal.ZERO;
        BigDecimal costoTotal = BigDecimal.ZERO;
        
        int ordenTramo = 1;
        
        // Tramo 1: Origen → Primer Depósito (si hay depósitos)
        String ubicacionActual = request.origen();
        if (!depositos.isEmpty()) {
            DepositoResponse primerDeposito = depositos.get(0);
            String destino = primerDeposito.nombre() + " (" + primerDeposito.direccion() + ")";
            
            DatosViaje viaje = mapsIntegrationService.calcularDatosViaje(ubicacionActual, destino);
            BigDecimal distancia = BigDecimal.valueOf(viaje.distanciaKm()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal tiempo = BigDecimal.valueOf(viaje.tiempoEstimadoHoras()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal costo = calcularCostoTramo(distancia, dimensiones);
            
            tramos.add(new TramoTentativoDto(
                    ubicacionActual,
                    destino,
                    "ORIGEN_DEPOSITO",
                    distancia,
                    tiempo,
                    costo,
                    ordenTramo++
            ));
            
            distanciaTotal = distanciaTotal.add(distancia);
            tiempoTotal = tiempoTotal.add(tiempo);
            costoTotal = costoTotal.add(costo);
            
            ubicacionActual = destino;
            logger.info("Tramo 1: {} -> {} | {}km | {}h | ${}", 
                       request.origen(), destino, distancia, tiempo, costo);
        }
        
        // Tramo 2: Depósito → Destino Final
        DatosViaje viajeFinal = mapsIntegrationService.calcularDatosViaje(ubicacionActual, request.destino());
        BigDecimal distanciaFinal = BigDecimal.valueOf(viajeFinal.distanciaKm()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal tiempoFinal = BigDecimal.valueOf(viajeFinal.tiempoEstimadoHoras()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal costoFinal = calcularCostoTramo(distanciaFinal, dimensiones);
        
        tramos.add(new TramoTentativoDto(
                ubicacionActual,
                request.destino(),
                depositos.isEmpty() ? "DIRECTO" : "DEPOSITO_DESTINO",
                distanciaFinal,
                tiempoFinal,
                costoFinal,
                ordenTramo
        ));
        
        distanciaTotal = distanciaTotal.add(distanciaFinal);
        tiempoTotal = tiempoTotal.add(tiempoFinal);
        costoTotal = costoTotal.add(costoFinal);
        
        logger.info("Tramo {}: {} -> {} | {}km | {}h | ${}", 
                   ordenTramo, ubicacionActual, request.destino(), distanciaFinal, tiempoFinal, costoFinal);
        
        // 4. Construir respuesta
        logger.info("Ruta tentativa calculada: {} tramos | {}km totales | {}h totales | ${} total", 
                   tramos.size(), distanciaTotal, tiempoTotal, costoTotal);
        
        return new RutaTentativaResponse(
                idSolicitud,
                request.origen(),
                request.destino(),
                request.idContenedor(),
                tramos,
                distanciaTotal,
                tiempoTotal,
                costoTotal,
                "Ruta tentativa calculada exitosamente con " + tramos.size() + " tramo(s)"
        );
    }
    
    /**
     * Calcula el costo de un tramo basado en distancia y dimensiones del contenedor
     */
    private BigDecimal calcularCostoTramo(BigDecimal distanciaKm, DimensionesContenedor dimensiones) {
        // Costo por distancia
        BigDecimal costoPorDistancia = distanciaKm.multiply(TARIFA_POR_KM);
        
        // Costo por peso
        BigDecimal costoPorPeso = BigDecimal.valueOf(dimensiones.peso())
                .multiply(TARIFA_POR_KG);
        
        // Costo por volumen
        BigDecimal costoPorVolumen = BigDecimal.valueOf(dimensiones.volumen())
                .multiply(TARIFA_POR_M3);
        
        // Costo total del tramo
        BigDecimal costoTotal = costoPorDistancia
                .add(costoPorPeso)
                .add(costoPorVolumen)
                .setScale(2, RoundingMode.HALF_UP);
        
        logger.debug("Costo tramo: distancia=${} + peso=${} + volumen=${} = ${}", 
                    costoPorDistancia, costoPorPeso, costoPorVolumen, costoTotal);
        
        return costoTotal;
    }
}
