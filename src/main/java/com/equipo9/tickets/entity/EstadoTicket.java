package com.equipo9.tickets.entity;

public enum EstadoTicket {
    ABIERTO("Ticket registrado, pendiente de asignación"),
    EN_PROCESO("Un técnico está trabajando en la solución"),
    RESUELTO("Solución aplicada, pendiente de confirmación del cliente"),
    CERRADO("Ticket finalizado"),
    RECHAZADO("Ticket descartado o no procedente");

    private final String descripcion;

    EstadoTicket(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isFinal() {
        return this == RESUELTO || this == CERRADO || this == RECHAZADO;
    }
}
