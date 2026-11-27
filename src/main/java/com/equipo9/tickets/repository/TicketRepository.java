package com.equipo9.tickets.repository;

import com.equipo9.tickets.entity.Ticket;
import com.equipo9.tickets.entity.TipoTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByIdAndTipo(Long id, TipoTicket tipo);

    Optional<Ticket> findByNumero(String numero);

    long countByTipo(TipoTicket tipo);
}