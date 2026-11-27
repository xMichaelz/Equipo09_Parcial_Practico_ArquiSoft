package com.equipo9.tickets.dto;

import com.equipo9.tickets.entity.CanalAtencion;
import com.equipo9.tickets.entity.CategoriaPqrs;
import com.equipo9.tickets.entity.PrioridadTicket;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Campos propuestos para un ticket PQRS de telecomunicaciones.
 */
@Schema(name = "CrearPqrsRequest", description = "Datos para registrar un ticket PQRS")
public class CrearPqrsRequest {

    @Schema(description = "Id del cliente que radica la PQRS", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "clienteId es obligatorio")
    private Long clienteId;

    @Schema(description = "Id del servicio de telecomunicaciones afectado", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "servicioId es obligatorio")
    private Long servicioId;

    @Schema(description = "Tipo de PQRS", example = "QUEJA", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "categoriaPqrs es obligatoria (PETICION, QUEJA, RECLAMO o SUGERENCIA)")
    private CategoriaPqrs categoriaPqrs;

    @Schema(description = "Resumen corto", example = "Cobro indebido en factura", maxLength = 200, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "asunto es obligatorio")
    @Size(max = 200, message = "asunto no puede superar 200 caracteres")
    private String asunto;

    @Schema(description = "Detalle de la solicitud", example = "Aparece un cargo por un servicio que no contraté.", maxLength = 4000, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "descripcion es obligatoria")
    @Size(max = 4000, message = "descripcion no puede superar 4000 caracteres")
    private String descripcion;

    @Schema(description = "Prioridad (por defecto MEDIA)", example = "ALTA")
    private PrioridadTicket prioridad = PrioridadTicket.MEDIA;

    @Schema(description = "Canal por el que se radica (por defecto WEB)", example = "WEB")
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
