package com.tpi.logistica.operaciones.dto.responses;

public class CiudadResponse {

    private Long idCiudad;
    private String nombre;

    public CiudadResponse() {
    }

    public CiudadResponse(Long idCiudad, String nombre) {
        this.idCiudad = idCiudad;
        this.nombre = nombre;
    }

    public Long getIdCiudad() {
        return idCiudad;
    }

    public void setIdCiudad(Long idCiudad) {
        this.idCiudad = idCiudad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
