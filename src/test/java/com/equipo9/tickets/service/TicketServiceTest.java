package com.equipo9.tickets.service;

import com.equipo9.tickets.dto.CrearPqrsRequest;
import com.equipo9.tickets.dto.EstadoTicketResponse;
import com.equipo9.tickets.dto.TicketResponse;
import com.equipo9.tickets.entity.*;
import com.equipo9.tickets.exception.ResourceNotFoundException;
import com.equipo9.tickets.repository.ClienteRepository;
import com.equipo9.tickets.repository.ServicioRepository;
import com.equipo9.tickets.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private ServicioRepository servicioRepository;
    @Mock
    private TicketMapper ticketMapper;

    private TicketService ticketService;

    private Cliente cliente;
    private Servicio servicio;
    private Ticket incidencia;

    @BeforeEach
    void setUp() {
        ticketService = new TicketService(ticketRepository, clienteRepository, servicioRepository,
                ticketMapper, new SimpleMeterRegistry());

        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setDocumento("1001234567");
        cliente.setNombre("Ana María Rojas");
        cliente.setEmail("ana.rojas@email.com");
        cliente.setActivo(true);

        servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("INT-100");
        servicio.setNombre("Internet Fibra 300 Mbps");
        servicio.setTipo(TipoServicio.INTERNET);
        servicio.setActivo(true);

        incidencia = new Ticket();
        incidencia.setId(1L);
        incidencia.setNumero("INC-2026-0001");
        incidencia.setTipo(TipoTicket.INCIDENCIA);
        incidencia.setEstado(EstadoTicket.EN_PROCESO);
        incidencia.setPrioridad(PrioridadTicket.ALTA);
        incidencia.setAsunto("Sin servicio de internet");
        incidencia.setDescripcion("Pérdida de conectividad");
        incidencia.setCliente(cliente);
        incidencia.setServicio(servicio);
        incidencia.setCreadoEn(LocalDateTime.now());
        incidencia.setActualizadoEn(LocalDateTime.now());
    }

    @Test
    void consultarEstadoIncidencia_ok() {
        EstadoTicketResponse esperado = new EstadoTicketResponse();
        esperado.setId(1L);
        esperado.setEstado(EstadoTicket.EN_PROCESO);

        when(ticketRepository.findByIdAndTipo(1L, TipoTicket.INCIDENCIA)).thenReturn(Optional.of(incidencia));
        when(ticketMapper.toEstadoResponse(incidencia)).thenReturn(esperado);

        EstadoTicketResponse resultado = ticketService.consultarEstadoIncidencia(1L);

        assertEquals(EstadoTicket.EN_PROCESO, resultado.getEstado());
        verify(ticketRepository).findByIdAndTipo(1L, TipoTicket.INCIDENCIA);
    }

    @Test
    void consultarEstadoIncidencia_noEncontrado() {
        when(ticketRepository.findByIdAndTipo(99L, TipoTicket.INCIDENCIA)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ticketService.consultarEstadoIncidencia(99L));
    }

    @Test
    void crearPqrs_ok() {
        CrearPqrsRequest request = new CrearPqrsRequest();
        request.setClienteId(1L);
        request.setServicioId(1L);
        request.setCategoriaPqrs(CategoriaPqrs.QUEJA);
        request.setAsunto("Facturación incorrecta");
        request.setDescripcion("Se cobró un cargo no autorizado");
        request.setPrioridad(PrioridadTicket.ALTA);
        request.setCanal(CanalAtencion.WEB);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(ticketRepository.countByTipo(TipoTicket.PQRS)).thenReturn(1L);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket t = invocation.getArgument(0);
            t.setId(10L);
            return t;
        });

        TicketResponse mapeado = new TicketResponse();
        mapeado.setId(10L);
        mapeado.setNumero("PQRS-2026-0002");
        when(ticketMapper.toTicketResponse(any(Ticket.class))).thenReturn(mapeado);

        TicketResponse resultado = ticketService.crearPqrs(request);

        assertEquals(10L, resultado.getId());
        ArgumentCaptor<Ticket> captor = ArgumentCaptor.forClass(Ticket.class);
        verify(ticketRepository).save(captor.capture());
        Ticket guardado = captor.getValue();
        assertEquals(TipoTicket.PQRS, guardado.getTipo());
        assertEquals(EstadoTicket.ABIERTO, guardado.getEstado());
        assertEquals(CategoriaPqrs.QUEJA, guardado.getCategoriaPqrs());
        assertTrue(guardado.getNumero().startsWith("PQRS-"));
    }
}
