package com.equipo9.tickets.config;

import com.equipo9.tickets.dto.ClienteResumenDto;
import com.equipo9.tickets.dto.EstadoTicketV2Response;
import com.equipo9.tickets.dto.ServicioResumenDto;
import com.equipo9.tickets.dto.TicketResponse;
import com.equipo9.tickets.entity.EstadoTicket;
import com.equipo9.tickets.entity.TipoServicio;
import com.equipo9.tickets.entity.TipoTicket;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que los DTO cacheados se puedan serializar y deserializar con el
 * serializador real de Redis (los tests de integración usan caché simple en memoria
 * y no pasan por este camino).
 */
class CacheConfigTest {

    private final GenericJackson2JsonRedisSerializer serializer = CacheConfig.redisValueSerializer();
    private final LocalDateTime fecha = LocalDateTime.of(2026, 11, 27, 10, 30, 15);

    @Test
    void ticketResponseSobreviveIdaYVueltaPorRedis() {
        TicketResponse original = new TicketResponse();
        original.setId(1L);
        original.setNumero("INC-2026-0001");
        original.setTipo(TipoTicket.INCIDENCIA);
        original.setEstado(EstadoTicket.EN_PROCESO);
        original.setCreadoEn(fecha);
        original.setActualizadoEn(fecha);
        original.setCliente(new ClienteResumenDto(1L, "1001234567", "Ana", "ana@email.com", "300"));
        original.setServicio(new ServicioResumenDto(1L, "INT-100", "Internet", TipoServicio.INTERNET));

        Object copia = serializer.deserialize(serializer.serialize(original));

        assertThat(copia).isInstanceOf(TicketResponse.class);
        TicketResponse ticket = (TicketResponse) copia;
        assertThat(ticket.getCreadoEn()).isEqualTo(fecha);
        assertThat(ticket.getEstado()).isEqualTo(EstadoTicket.EN_PROCESO);
        assertThat(ticket.getCliente().getNombre()).isEqualTo("Ana");
        assertThat(ticket.getServicio().getTipo()).isEqualTo(TipoServicio.INTERNET);
    }

    @Test
    void estadoV2ConservaSuTipoYCamposExtra() {
        EstadoTicketV2Response original = new EstadoTicketV2Response();
        original.setId(4L);
        original.setEstado(EstadoTicket.RESUELTO);
        original.setCreadoEn(fecha);
        original.setDescripcionEstado("Solución aplicada");
        original.setFinalizado(true);
        original.setHorasDesdeCreacion(5);

        Object copia = serializer.deserialize(serializer.serialize(original));

        assertThat(copia).isInstanceOf(EstadoTicketV2Response.class);
        EstadoTicketV2Response estado = (EstadoTicketV2Response) copia;
        assertThat(estado.getCreadoEn()).isEqualTo(fecha);
        assertThat(estado.isFinalizado()).isTrue();
        assertThat(estado.getHorasDesdeCreacion()).isEqualTo(5);
    }
}
