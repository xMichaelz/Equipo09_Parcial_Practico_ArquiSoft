package com.equipo9.tickets.dto;

import com.equipo9.tickets.entity.CanalAtencion;
import com.equipo9.tickets.entity.CategoriaPqrs;
import com.equipo9.tickets.entity.PrioridadTicket;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Campos propuestos para un ticket PQRS de telecomunicaciones.
 */
public class CrearPqrsRequest {

    @NotNull(message = "clienteId es obligatorio")
    private Long clienteId;

    @NotNull(message = "servicioId es obligatorio")
    private Long servicioId;

    @NotNull(message = "categoriaPqrs es obligatoria (PETICION, QUEJA, RECLAMO o SUGERENCIA)")
    private CategoriaPqrs categoriaPqrs;

    @NotBlank(message = "asunto es obligatorio")
    @Size(max = 200, message = "asunto no puede superar 200 caracteres")
    private String asunto;

    @NotBlank(message = "descripcion es obligatoria")
    @Size(max = 4000, message = "descripcion no puede superar 4000 caracteres")
    private String descripcion;

    private PrioridadTicket prioridad = PrioridadTicket.MEDIA;

    private CanalAtencion canal = CanalAtencion.WEB;

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public CategoriaPqrs getCategoriaPqrs() {
        return categoriaPqrs;
    }

    public void setCategoriaPqrs(CategoriaPqrs categoriaPqrs) {
        this.categoriaPqrs = categoriaPqrs;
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

    public PrioridadTicket getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(PrioridadTicket prioridad) {
        this.prioridad = prioridad;
    }

    public CanalAtencion getCanal() {
        return canal;
    }

    public void setCanal(CanalAtencion canal) {
        this.canal = canal;
    }
}
