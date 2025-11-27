package com.tpi.logistica.clientes.service;

import com.tpi.logistica.clientes.domain.Cliente;
import com.tpi.logistica.clientes.domain.Contenedor;
import com.tpi.logistica.clientes.dto.ClienteCreateRequest;
import com.tpi.logistica.clientes.dto.ClienteResponse;
import com.tpi.logistica.clientes.dto.SolicitudCreateRequest;
import com.tpi.logistica.clientes.dto.SolicitudResponse;
import com.tpi.logistica.clientes.repositories.ClienteRepository;
import com.tpi.logistica.clientes.repositories.ContenedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClienteServiceImpl implements ClienteService {
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ContenedorRepository contenedorRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${solicitudes.service.url:http://localhost:8082}")
    private String solicitudesServiceUrl;
    
    /**
     * Crear un nuevo cliente
     */
    @Override
    public ClienteResponse crearCliente(ClienteCreateRequest request) {
        Cliente cliente = new Cliente();
        cliente.setDni(request.getDni());
        cliente.setNombre(request.getNombre());
        cliente.setTelefono(request.getTelefono());
        
        Cliente clienteGuardado = clienteRepository.save(cliente);
        return mapToResponse(clienteGuardado);
    }
    
    /**
     * Obtener cliente por DNI
     */
    @Override
    public Optional<ClienteResponse> obtenerClientePorDni(String dni) {
        return clienteRepository.findById(dni).map(this::mapToResponse);
    }
    
    /**
     * Listar todos los clientes
     */
    @Override
    public List<ClienteResponse> listarClientes() {
        return clienteRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Actualizar cliente
     */
    @Override
    public ClienteResponse actualizarCliente(String dni, ClienteCreateRequest request) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(dni);
        if (clienteOpt.isPresent()) {
            Cliente cliente = clienteOpt.get();
            cliente.setNombre(request.getNombre());
            cliente.setTelefono(request.getTelefono());
            
            Cliente clienteActualizado = clienteRepository.save(cliente);
            return mapToResponse(clienteActualizado);
        }
        return null;
    }
    
    /**
     * Eliminar cliente
     */
    @Override
    public boolean eliminarCliente(String dni) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(dni);
        if (clienteOpt.isPresent()) {
            clienteRepository.deleteById(dni);
            return true;
        }
        return false;
    }
    
    /**
     * Crear contenedor para un cliente
     */
    @Override
    public void crearContenedor(String dni, Contenedor contenedor) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(dni);
        if (clienteOpt.isPresent()) {
            contenedor.setDni(dni);
            if (contenedor.getIdEstado() == null) {
                contenedor.setIdEstado(1); // DISPONIBLE por defecto
            }
            contenedorRepository.save(contenedor);
        }
    }
    
    /**
     * Listar contenedores por cliente
     */
    @Override
    public List<Contenedor> listarContenedoresPorCliente(String dni) {
        return contenedorRepository.findByDni(dni);
    }
    
    /**
     * Listar todos los contenedores
     */
    @Override
    public List<Contenedor> listarTodosLosContenedores() {
        return contenedorRepository.findAll();
    }
    
    /**
     * Obtener contenedor por ID
     */
    @Override
    public Optional<Contenedor> obtenerContenedorPorId(Integer id) {
        return contenedorRepository.findById(id);
    }
    
    /**
     * REQUERIMIENTO 1: Registrar nueva solicitud en el servicio de solicitudes
     * El cliente registra una nueva solicitud de transporte
     */
    @Override
    public SolicitudResponse registrarNuevaSolicitud(SolicitudCreateRequest request) {
        // Validar que el cliente existe
        Optional<Cliente> clienteOpt = clienteRepository.findById(request.getClienteId().toString());
        if (!clienteOpt.isPresent()) {
            throw new RuntimeException("Cliente no encontrado con ID: " + request.getClienteId());
        }
        
        // Validar que el contenedor existe y pertenece al cliente
        Optional<Contenedor> contenedorOpt = contenedorRepository.findById(request.getContenedorId().intValue());
        if (!contenedorOpt.isPresent()) {
            throw new RuntimeException("Contenedor no encontrado con ID: " + request.getContenedorId());
        }
        
        Contenedor contenedor = contenedorOpt.get();
        if (!contenedor.getDni().equals(request.getClienteId().toString())) {
            throw new RuntimeException("El contenedor no pertenece al cliente especificado");
        }
        
        // Llamar al endpoint del servicio de solicitudes para crear la solicitud
        try {
            // CORREGIDO: Agregado /v1 para coincidir con el controller del compañero
            String url = solicitudesServiceUrl + "/api/v1/solicitudes";
            
            // Crear el objeto a enviar
            SolicitudCreateRequest solicitudRequest = new SolicitudCreateRequest();
            solicitudRequest.setClienteId(request.getClienteId());
            solicitudRequest.setContenedorId(request.getContenedorId());
            solicitudRequest.setDescripcion(request.getDescripcion());
            solicitudRequest.setOrigen(request.getOrigen());
            solicitudRequest.setDestino(request.getDestino());
            solicitudRequest.setComentarios(request.getComentarios());
            
            // Realizar la llamada HTTP POST (El token se inyecta solo gracias a ClientConfig)
            SolicitudResponse response = restTemplate.postForObject(
                    url,
                    solicitudRequest,
                    SolicitudResponse.class
            );
            
            // Cambiar el estado del contenedor a EN_TRANSITO (id_estado = 2)
            contenedor.setIdEstado(2);
            contenedorRepository.save(contenedor);
            
            return response;
            
        } catch (Exception e) {
            throw new RuntimeException("Error al registrar solicitud en el servicio de solicitudes: " + e.getMessage(), e);
        }
    }

    /**
     * REQUERIMIENTO 2: Listar todas las solicitudes de un cliente
     */
    @Override
    public List<SolicitudResponse> listarSolicitudesCliente(String dni) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(dni);
        if (!clienteOpt.isPresent()) {
            throw new RuntimeException("Cliente no encontrado con DNI: " + dni);
        }

        try {
            // CORREGIDO: Agregado /v1
            String url = solicitudesServiceUrl + "/api/v1/solicitudes?clienteId=" + dni;

            SolicitudResponse[] solicitudesArray = restTemplate.getForObject(url, SolicitudResponse[].class);

            if (solicitudesArray != null) {
                return java.util.Arrays.asList(solicitudesArray);
            }
            return java.util.Collections.emptyList();

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener solicitudes del cliente: " + e.getMessage(), e);
        }
    }

    /**
     * REQUERIMIENTO 2: Obtener una solicitud específica de un cliente
     */
    @Override
    public SolicitudResponse obtenerSolicitudCliente(String dni, Long solicitudId) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(dni);
        if (!clienteOpt.isPresent()) {
            throw new RuntimeException("Cliente no encontrado con DNI: " + dni);
        }

        try {
            // CORREGIDO: Agregado /v1
            String url = solicitudesServiceUrl + "/api/v1/solicitudes/" + solicitudId;

            SolicitudResponse solicitud = restTemplate.getForObject(url, SolicitudResponse.class);

            if (solicitud == null) {
                throw new RuntimeException("Solicitud no encontrada con ID: " + solicitudId);
            }

            if (!solicitud.getClienteId().equals(dni)) {
                throw new RuntimeException("La solicitud no pertenece al cliente especificado");
            }

            return solicitud;

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener solicitud: " + e.getMessage(), e);
        }
    }

    /**
     * REQUERIMIENTO 2: Obtener el estado actual de una solicitud
     */
    @Override
    public Object obtenerEstadoSolicitud(String dni, Long solicitudId) {
        SolicitudResponse solicitud = obtenerSolicitudCliente(dni, solicitudId);

        return new java.util.HashMap<String, Object>() {{
            put("solicitudId", solicitud.getId());
            put("clienteId", solicitud.getClienteId());
            put("estado", solicitud.getEstado());
            put("fechaRegistro", solicitud.getFechaRegistro());
            put("costoEstimado", solicitud.getCostoEstimado());
            put("tiempoEstimadoHoras", solicitud.getTiempoEstimadoHoras());
            put("contenedorId", solicitud.getContenedorId());
            put("descripcion", solicitud.getDescripcion());
        }};
    }
    
    // ... (El resto de los métodos para contenedores siguen igual) ...
    
    @Override
    public Optional<Object> obtenerDimensionesContenedor(Integer idContenedor) {
        return contenedorRepository.findById(idContenedor).map(contenedor -> {
            return new java.util.HashMap<String, Object>() {{
                put("idContenedor", contenedor.getIdContenedor());
                put("peso", contenedor.getPeso());
                put("volumen", contenedor.getVolumen());
            }};
        });
    }
    
    @Override
    public List<Contenedor> obtenerContenedorPorCliente(String idCliente) {
        return contenedorRepository.findByDni(idCliente);
    }
    
    @Override
    public List<Contenedor> listarContenedoresEnDeposito() {
        return contenedorRepository.findAll().stream()
                .filter(c -> c.getIdEstado() != null && c.getIdEstado() == 4)
                .collect(Collectors.toList());
    }
    
    @Override
    public Optional<Object> obtenerEstadoContenedor(Integer idContenedor) {
        return contenedorRepository.findById(idContenedor).map(contenedor -> {
            String nombreEstado = mapIdEstadoToNombre(contenedor.getIdEstado());
            return new java.util.HashMap<String, Object>() {{
                put("idContenedor", contenedor.getIdContenedor());
                put("idEstado", contenedor.getIdEstado());
                put("nombreEstado", nombreEstado);
            }};
        });
    }
    
    @Override
    public boolean actualizarEstadoContenedor(Integer idContenedor, Integer idEstado) {
        Optional<Contenedor> contenedorOpt = contenedorRepository.findById(idContenedor);
        if (contenedorOpt.isPresent()) {
            Contenedor contenedor = contenedorOpt.get();
            contenedor.setIdEstado(idEstado);
            contenedorRepository.save(contenedor);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean eliminarContenedor(Integer idContenedor) {
        Optional<Contenedor> contenedorOpt = contenedorRepository.findById(idContenedor);
        if (contenedorOpt.isPresent()) {
            contenedorRepository.deleteById(idContenedor);
            return true;
        }
        return false;
    }
    
    @Override
    public List<com.tpi.logistica.clientes.dto.ContenedorPendienteResponse> listarContenedoresPendientes(String dni) {
        List<Contenedor> contenedores;
        
        if (dni != null && !dni.trim().isEmpty()) {
            contenedores = contenedorRepository.findContenedoresPendientesByDni(dni);
        } else {
            contenedores = contenedorRepository.findContenedoresPendientes();
        }
        
        return contenedores.stream()
                .map(c -> {
                    com.tpi.logistica.clientes.dto.ContenedorPendienteResponse response = 
                            new com.tpi.logistica.clientes.dto.ContenedorPendienteResponse();
                    response.setIdContenedor(c.getIdContenedor());
                    response.setDni(c.getDni());
                    response.setPeso(c.getPeso());
                    response.setVolumen(c.getVolumen());
                    response.setIdEstado(c.getIdEstado());
                    
                    String nombreEstado = mapIdEstadoToNombre(c.getIdEstado());
                    response.setNombreEstado(nombreEstado);
                    
                    Optional<Cliente> cliente = clienteRepository.findById(c.getDni());
                    response.setNombreCliente(cliente.map(Cliente::getNombre).orElse("Desconocido"));
                    
                    String ubicacion = determinarUbicacionPorEstado(nombreEstado);
                    response.setUbicacionActual(ubicacion);
                    
                    return response;
                })
                .collect(Collectors.toList());
    }
    
    private String determinarUbicacionPorEstado(String nombreEstado) {
        switch (nombreEstado) {
            case "RETIRADO": return "En tránsito - Origen";
            case "EN_VIAJE": return "En tránsito - En ruta";
            case "EN_DEPOSITO": return "En depósito intermedio";
            default: return "Ubicación desconocida";
        }
    }
    
    private String mapIdEstadoToNombre(Integer idEstado) {
        if (idEstado == null) return "DESCONOCIDO";
        switch (idEstado) {
            case 1: return "RETIRADO";
            case 2: return "EN_VIAJE";
            case 3: return "ENTREGADO";
            case 4: return "EN_DEPOSITO";
            default: return "DESCONOCIDO";
        }
    }
    
    private ClienteResponse mapToResponse(Cliente cliente) {
        ClienteResponse response = new ClienteResponse();
        response.setDni(cliente.getDni());
        response.setNombre(cliente.getNombre());
        response.setTelefono(cliente.getTelefono());
        response.setIdContenedor(cliente.getIdContenedor());
        response.setIdSolicitud(cliente.getIdSolicitud());
        return response;
    }
}