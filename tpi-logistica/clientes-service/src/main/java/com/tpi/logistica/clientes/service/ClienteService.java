package com.tpi.logistica.clientes.service;

import com.tpi.logistica.clientes.domain.Contenedor;
import com.tpi.logistica.clientes.dto.ClienteCreateRequest;
import com.tpi.logistica.clientes.dto.ClienteResponse;
import com.tpi.logistica.clientes.dto.SolicitudCreateRequest;
import com.tpi.logistica.clientes.dto.SolicitudResponse;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para Cliente
 * Define operaciones de cliente, contenedor e integración con solicitudes
 */
public interface ClienteService {
    
    // Operaciones de Cliente
    ClienteResponse crearCliente(ClienteCreateRequest request);
    Optional<ClienteResponse> obtenerClientePorDni(String dni);
    List<ClienteResponse> listarClientes();
    ClienteResponse actualizarCliente(String dni, ClienteCreateRequest request);
    boolean eliminarCliente(String dni);
    
    // Operaciones de Contenedor
    void crearContenedor(String dni, Contenedor contenedor);
    List<Contenedor> listarContenedoresPorCliente(String dni);
    List<Contenedor> listarTodosLosContenedores();
    Optional<Contenedor> obtenerContenedorPorId(Integer id);
    
    // Nuevos endpoints para Contenedor
    /**
     * Obtiene peso y volumen de un contenedor para cálculo de restricción de camión
     * Endpoint expuesto para flota_service: GET /contenedores/dimensiones/{id_contenedor}
     */
    Optional<Object> obtenerDimensionesContenedor(Integer idContenedor);
    
    /**
     * Consulta a qué cliente corresponde un contenedor
     * GET /contenedores/{id_cliente}
     */
    List<Contenedor> obtenerContenedorPorCliente(String idCliente);
    
    /**
     * Obtiene todos los contenedores que están en estado "EN_DEPOSITO"
     * GET /contenedores/en_deposito
     */
    List<Contenedor> listarContenedoresEnDeposito();
    
    /**
     * Consulta el estado de un contenedor asociado a un cliente
     * GET /contenedores/{id_contenedor}/estado
     */
    Optional<Object> obtenerEstadoContenedor(Integer idContenedor);
    
    /**
     * Actualiza el estado (id_estado) de un contenedor
     * PATCH /contenedores/estado/{id_contenedor}
     */
    boolean actualizarEstadoContenedor(Integer idContenedor, Integer idEstado);
    
    /**
     * Elimina un contenedor
     * DELETE /contenedores/borrar/{id_contenedor}
     */
    boolean eliminarContenedor(Integer idContenedor);
    
    /**
     * RF09 - Consultar Contenedores Pendientes
     * Obtiene todos los contenedores NO entregados (estado != 3)
     * Opcionalmente filtra por DNI de cliente
     * @param dni DNI del cliente (opcional)
     * @return Lista de contenedores pendientes con información de ubicación
     */
    List<com.tpi.logistica.clientes.dto.ContenedorPendienteResponse> listarContenedoresPendientes(String dni);
    
    // Integración con Solicitudes Service - Requerimiento 1
    SolicitudResponse registrarNuevaSolicitud(SolicitudCreateRequest request);
    
    // Consultas de Solicitudes - Requerimiento 2
    /**
     * Obtiene todas las solicitudes de un cliente específico
     * @param dni DNI del cliente
     * @return Lista de solicitudes del cliente
     */
    List<SolicitudResponse> listarSolicitudesCliente(String dni);
    
    /**
     * Obtiene una solicitud específica de un cliente
     * @param dni DNI del cliente
     * @param solicitudId ID de la solicitud
     * @return Datos completos de la solicitud
     */
    SolicitudResponse obtenerSolicitudCliente(String dni, Long solicitudId);
    
    /**
     * Obtiene el estado actual de una solicitud
     * @param dni DNI del cliente
     * @param solicitudId ID de la solicitud
     * @return Información del estado actual
     */
    Object obtenerEstadoSolicitud(String dni, Long solicitudId);
}
