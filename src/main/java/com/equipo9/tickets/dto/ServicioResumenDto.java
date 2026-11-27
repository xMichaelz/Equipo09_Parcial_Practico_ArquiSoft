package com.equipo9.tickets.dto;

import com.equipo9.tickets.entity.TipoServicio;

public class ServicioResumenDto {

    private Long id;
    private String codigo;
    private String nombre;
    private TipoServicio tipo;

    public ServicioResumenDto() {
    }

    public ServicioResumenDto(Long id, String codigo, String nombre, TipoServicio tipo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoServicio getTipo() {
        return tipo;
    }

    public void setTipo(TipoServicio tipo) {
        this.tipo = tipo;
    }
}
