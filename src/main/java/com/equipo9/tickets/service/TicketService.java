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
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

import static com.equipo9.tickets.config.CacheConfig.CACHE_ESTADO_V1;
import static com.equipo9.tickets.config.CacheConfig.CACHE_ESTADO_V2;
import static com.equipo9.tickets.config.CacheConfig.CACHE_TICKET;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ClienteRepository clienteRepository;
    private final ServicioRepository servicioRepository;
    private final TicketMapper ticketMapper;
    private final MeterRegistry meterRegistry;

    public TicketService(TicketRepository ticketRepository,
                         ClienteRepository clienteRepository,
                         ServicioRepository servicioRepository,
                         TicketMapper ticketMapper,
                         MeterRegistry meterRegistry) {
        this.ticketRepository = ticketRepository;
        this.clienteRepository = clienteRepository;
        this.servicioRepository = servicioRepository;
        this.ticketMapper = ticketMapper;
        this.meterRegistry = meterRegistry;
    }

    /**
     * Lista paginada de tickets (punto 14).
     */
    @Transactional(readOnly = true)
    public Page<TicketResponse> listarTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable).map(ticketMapper::toTicketResponse);
    }

    /**
     * Consulta el estado de un ticket de atención a incidencias (internet / TV).
     * Resultado cacheado en Redis (o caché simple en perfiles de demo/test).
     */
    @Cacheable(cacheNames = CACHE_ESTADO_V1, key = "#ticketId")
    @Transactional(readOnly = true)
    public EstadoTicketResponse consultarEstadoIncidencia(Long ticketId) {
        return ticketMapper.toEstadoResponse(buscarIncidencia(ticketId));
    }

    /**
     * Versión 2 del estado de una incidencia: agrega descripción del estado y tiempo transcurrido.
     */
    @Cacheable(cacheNames = CACHE_ESTADO_V2, key = "#ticketId")
    @Transactional(readOnly = true)
    public EstadoTicketV2Response consultarEstadoIncidenciaV2(Long ticketId) {
        return ticketMapper.toEstadoV2Response(buscarIncidencia(ticketId));
    }

    /**
     * Consulta el detalle completo de un ticket de cualquier tipo (INCIDENCIA o PQRS).
     */
    @Cacheable(cacheNames = CACHE_TICKET, key = "#ticketId")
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
     * Invalida entradas de caché relacionadas para no servir datos obsoletos.
     */
    @Caching(evict = {
            @CacheEvict(cacheNames = CACHE_TICKET, allEntries = true),
            @CacheEvict(cacheNames = CACHE_ESTADO_V1, allEntries = true),
            @CacheEvict(cacheNames = CACHE_ESTADO_V2, allEntries = true)
    })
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
        registrarMetricaPqrs(guardado);
        return ticketMapper.toTicketResponse(guardado);
    }

    /**
     * Métrica de negocio para Prometheus/Grafana (punto 13): tickets_pqrs_creados_total{categoria, servicio}.
     */
    private void registrarMetricaPqrs(Ticket ticket) {
        Counter.builder("tickets.pqrs.creados")
                .description("Tickets PQRS registrados")
                .tag("categoria", ticket.getCategoriaPqrs().name())
                .tag("servicio", ticket.getServicio().getTipo().name())
                .register(meterRegistry)
                .increment();
    }

    private String generarNumeroPqrs() {
        long secuencia = ticketRepository.countByTipo(TipoTicket.PQRS) + 1;
        return String.format("PQRS-%d-%04d", Year.now().getValue(), secuencia);
    }
}
