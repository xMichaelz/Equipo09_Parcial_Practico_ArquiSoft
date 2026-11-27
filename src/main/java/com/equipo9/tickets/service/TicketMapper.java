package com.equipo9.tickets.service;

import com.equipo9.tickets.dto.ClienteResumenDto;
import com.equipo9.tickets.dto.EstadoTicketResponse;
import com.equipo9.tickets.dto.EstadoTicketV2Response;
import com.equipo9.tickets.dto.ServicioResumenDto;
import com.equipo9.tickets.dto.TicketResponse;
import com.equipo9.tickets.entity.Cliente;
import com.equipo9.tickets.entity.Servicio;
import com.equipo9.tickets.entity.Ticket;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class TicketMapper {

    public EstadoTicketResponse toEstadoResponse(Ticket ticket) {
        return fillEstado(new EstadoTicketResponse(), ticket);
    }

    public EstadoTicketV2Response toEstadoV2Response(Ticket ticket) {
        EstadoTicketV2Response response = fillEstado(new EstadoTicketV2Response(), ticket);
        response.setDescripcionEstado(ticket.getEstado().getDescripcion());
        response.setFinalizado(ticket.getEstado().isFinal());
        if (ticket.getCreadoEn() != null) {
            response.setHorasDesdeCreacion(
                    Math.max(0, Duration.between(ticket.getCreadoEn(), LocalDateTime.now()).toHours()));
        }
        return response;
    }

    private <T extends EstadoTicketResponse> T fillEstado(T response, Ticket ticket) {
        response.setId(ticket.getId());
        response.setNumero(ticket.getNumero());
        response.setTipo(ticket.getTipo());
        response.setEstado(ticket.getEstado());
        response.setPrioridad(ticket.getPrioridad());
        response.setAsunto(ticket.getAsunto());
        response.setDescripcion(ticket.getDescripcion());
        response.setCreadoEn(ticket.getCreadoEn());
        response.setActualizadoEn(ticket.getActualizadoEn());
        response.setCliente(toClienteResumen(ticket.getCliente()));
        response.setServicio(toServicioResumen(ticket.getServicio()));
        return response;
    }

    public TicketResponse toTicketResponse(Ticket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setNumero(ticket.getNumero());
        response.setTipo(ticket.getTipo());
        response.setEstado(ticket.getEstado());
        response.setPrioridad(ticket.getPrioridad());
        response.setCategoriaPqrs(ticket.getCategoriaPqrs());
        response.setCanal(ticket.getCanal());
        response.setAsunto(ticket.getAsunto());
        response.setDescripcion(ticket.getDescripcion());
        response.setCreadoEn(ticket.getCreadoEn());
        response.setActualizadoEn(ticket.getActualizadoEn());
        response.setCliente(toClienteResumen(ticket.getCliente()));
        response.setServicio(toServicioResumen(ticket.getServicio()));
        return response;
    }

    public ClienteResumenDto toClienteResumen(Cliente cliente) {
        return new ClienteResumenDto(
                cliente.getId(),
                cliente.getDocumento(),
                cliente.getNombre(),
                cliente.getEmail(),
                cliente.getTelefono()
        );
    }

    public ServicioResumenDto toServicioResumen(Servicio servicio) {
        return new ServicioResumenDto(
                servicio.getId(),
                servicio.getCodigo(),
                servicio.getNombre(),
                servicio.getTipo()
        );
    }
}
