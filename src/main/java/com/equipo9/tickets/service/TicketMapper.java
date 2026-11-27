package com.equipo9.tickets.service;

import com.equipo9.tickets.dto.ClienteResumenDto;
import com.equipo9.tickets.dto.EstadoTicketResponse;
import com.equipo9.tickets.dto.ServicioResumenDto;
import com.equipo9.tickets.dto.TicketCreadoResponse;
import com.equipo9.tickets.entity.Cliente;
import com.equipo9.tickets.entity.Servicio;
import com.equipo9.tickets.entity.Ticket;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public EstadoTicketResponse toEstadoResponse(Ticket ticket) {
        EstadoTicketResponse response = new EstadoTicketResponse();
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

    public TicketCreadoResponse toCreadoResponse(Ticket ticket) {
        TicketCreadoResponse response = new TicketCreadoResponse();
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
