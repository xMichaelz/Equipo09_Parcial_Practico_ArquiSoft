package com.equipo9.tickets.dto;

import com.equipo9.tickets.entity.EstadoTicket;
import com.equipo9.tickets.entity.PrioridadTicket;
import com.equipo9.tickets.entity.TipoTicket;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Respuesta del GET (v1): estado de un ticket de atención a incidencias.
 */
@Schema(name = "EstadoTicketV1", description = "Estado de un ticket de incidencia (versión 1)")
public class EstadoTicketResponse {

    private Long id;
    private String numero;
    private TipoTicket tipo;
    private EstadoTicket estado;
    private PrioridadTicket prioridad;
    private String asunto;
    private String descripcion;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;
    private ClienteResumenDto cliente;
    private ServicioResumenDto servicio;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public TipoTicket getTipo() {
        return tipo;
    }

    public void setTipo(TipoTicket tipo) {
        this.tipo = tipo;
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public void setEstado(EstadoTicket estado) {
        this.estado = estado;
    }

    public PrioridadTicket getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(PrioridadTicket prioridad) {
        this.prioridad = prioridad;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }

    public ClienteResumenDto getCliente() {
        return cliente;
    }

    public void setCliente(ClienteResumenDto cliente) {
        this.cliente = cliente;
    }

    public ServicioResumenDto getServicio() {
        return servicio;
    }

    public void setServicio(ServicioResumenDto servicio) {
        this.servicio = servicio;
    }
}
