package com.tpi.logistica.operaciones.dto.responses;

import java.math.BigDecimal;

public class DepositoResponse {

    private Long idDeposito;
    private String nombre;
    private String direccion;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private CiudadResponse ciudad;

    public DepositoResponse() {
    }

    public DepositoResponse(Long idDeposito, String nombre, String direccion, BigDecimal latitud, BigDecimal longitud, CiudadResponse ciudad) {
        this.idDeposito = idDeposito;
        this.nombre = nombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.ciudad = ciudad;
    }

    public Long getIdDeposito() {
        return idDeposito;
    }

    public void setIdDeposito(Long idDeposito) {
        this.idDeposito = idDeposito;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
    }

    public CiudadResponse getCiudad() {
        return ciudad;
    }

    public void setCiudad(CiudadResponse ciudad) {
        this.ciudad = ciudad;
    }
}
