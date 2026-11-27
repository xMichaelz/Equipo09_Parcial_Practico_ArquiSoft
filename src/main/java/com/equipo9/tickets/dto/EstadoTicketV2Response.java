package com.equipo9.tickets.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Respuesta del GET de estado en la versión 2 de la API.
 * Mantiene todos los campos de v1 y agrega información derivada del estado.
 */
@Schema(name = "EstadoTicketV2", description = "Estado de un ticket de incidencia (versión 2: campos adicionales)")
public class EstadoTicketV2Response extends EstadoTicketResponse {

    @Schema(description = "Descripción legible del estado", example = "Un técnico está trabajando en la solución")
    private String descripcionEstado;

    @Schema(description = "Indica si el ticket ya no requiere más gestión (RESUELTO, CERRADO o RECHAZADO)")
    private boolean finalizado;

    @Schema(description = "Horas transcurridas desde la creación del ticket", example = "5")
    private long horasDesdeCreacion;

    public String getDescripcionEstado() {
        return descripcionEstado;
    }

    public void setDescripcionEstado(String descripcionEstado) {
        this.descripcionEstado = descripcionEstado;
    }

    public boolean isFinalizado() {
        return finalizado;
    }

    public void setFinalizado(boolean finalizado) {
        this.finalizado = finalizado;
    }

    public long getHorasDesdeCreacion() {
        return horasDesdeCreacion;
    }

    public void setHorasDesdeCreacion(long horasDesdeCreacion) {
        this.horasDesdeCreacion = horasDesdeCreacion;
    }
}
