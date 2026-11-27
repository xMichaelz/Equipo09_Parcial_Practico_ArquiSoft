package com.equipo9.tickets.service;

import com.equipo9.tickets.dto.CrearPqrsRequest;
import com.equipo9.tickets.dto.EstadoTicketResponse;
import com.equipo9.tickets.dto.EstadoTicketV2Response;
import com.equipo9.tickets.dto.TicketResponse;
import com.equipo9.tickets.entity.*;
import com.equipo9.tickets.exception.BusinessException;
import com.equipo9.tickets.exception.ResourceNotFoundException;
import com.equipo9.tickets.repository.ClienteRepository;
import com.equipo9.tickets.repository.ServicioRepository;
import com.equipo9.tickets.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ClienteRepository clienteRepository;
    private final ServicioRepository servicioRepository;
    private final TicketMapper ticketMapper;

    public TicketService(TicketRepository ticketRepository,
                         ClienteRepository clienteRepository,
                         ServicioRepository servicioRepository,
                         TicketMapper ticketMapper) {
        this.ticketRepository = ticketRepository;
        this.clienteRepository = clienteRepository;
        this.servicioRepository = servicioRepository;
        this.ticketMapper = ticketMapper;
    }

    /**
     * Consulta el estado de un ticket de atención a incidencias (internet / TV).
     */
    @Transactional(readOnly = true)
    public EstadoTicketResponse consultarEstadoIncidencia(Long ticketId) {
        return ticketMapper.toEstadoResponse(buscarIncidencia(ticketId));
    }

    /**
     * Versión 2 del estado de una incidencia: agrega descripción del estado y tiempo transcurrido.
     */
    @Transactional(readOnly = true)
    public EstadoTicketV2Response consultarEstadoIncidenciaV2(Long ticketId) {
        return ticketMapper.toEstadoV2Response(buscarIncidencia(ticketId));
    }

    /**
     * Consulta el detalle completo de un ticket de cualquier tipo (INCIDENCIA o PQRS).
     */
    @Transactional(readOnly = true)
    public TicketResponse obtenerTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un ticket con id " + ticketId));
        return ticketMapper.toTicketResponse(ticket);
    }

    private Ticket buscarIncidencia(Long ticketId) {
        return ticketRepository.findByIdAndTipo(ticketId, TipoTicket.INCIDENCIA)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró un ticket de incidencia con id " + ticketId
                ));
    }

    /**
     * Crea un nuevo ticket PQRS asociado a un cliente y un servicio de telecomunicaciones.
     */
    @Transactional
    public TicketResponse crearPqrs(CrearPqrsRequest request) {
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con id " + request.getClienteId()
                ));

        if (Boolean.FALSE.equals(cliente.getActivo())) {
            throw new BusinessException("El cliente indicado no está activo");
        }

        Servicio servicio = servicioRepository.findById(request.getServicioId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Servicio no encontrado con id " + request.getServicioId()
                ));

        if (Boolean.FALSE.equals(servicio.getActivo())) {
            throw new BusinessException("El servicio indicado no está activo");
        }

        Ticket ticket = new Ticket();
        ticket.setNumero(generarNumeroPqrs());
        ticket.setTipo(TipoTicket.PQRS);
        ticket.setEstado(EstadoTicket.ABIERTO);
        ticket.setPrioridad(request.getPrioridad() != null ? request.getPrioridad() : PrioridadTicket.MEDIA);
        ticket.setCategoriaPqrs(request.getCategoriaPqrs());
        ticket.setCanal(request.getCanal() != null ? request.getCanal() : CanalAtencion.WEB);
        ticket.setAsunto(request.getAsunto().trim());
        ticket.setDescripcion(request.getDescripcion().trim());
        ticket.setCliente(cliente);
        ticket.setServicio(servicio);

        Ticket guardado = ticketRepository.save(ticket);
        return ticketMapper.toTicketResponse(guardado);
    }

    private String generarNumeroPqrs() {
        long secuencia = ticketRepository.countByTipo(TipoTicket.PQRS) + 1;
        return String.format("PQRS-%d-%04d", Year.now().getValue(), secuencia);
    }
}