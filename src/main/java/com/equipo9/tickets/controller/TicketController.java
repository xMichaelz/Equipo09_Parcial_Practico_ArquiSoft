package com.equipo9.tickets.controller;

import com.equipo9.tickets.config.ApiVersion;
import com.equipo9.tickets.dto.CrearPqrsRequest;
import com.equipo9.tickets.dto.ErrorResponse;
import com.equipo9.tickets.dto.EstadoTicketResponse;
import com.equipo9.tickets.dto.EstadoTicketV2Response;
import com.equipo9.tickets.dto.TicketResponse;
import com.equipo9.tickets.entity.TipoTicket;
import com.equipo9.tickets.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * API REST de tickets.
 *
 * <ul>
 *     <li>JSON: todas las respuestas (éxito y error) son {@code application/json} (HAL).</li>
 *     <li>Versionamiento: header {@code X-API-Version}; el GET de estado tiene implementación v1 y v2.</li>
 *     <li>HATEOAS: cada recurso devuelve {@code _links} navegables.</li>
 *     <li>Códigos HTTP: 200, 201 (+ Location), 400, 404, 405, 406, 415, 422, 500.</li>
 *     <li>Caché Redis en consultas por id/estado y listado paginado (punto 14).</li>
 * </ul>
 */
@RestController
@RequestMapping(value = "/api/tickets", produces = {MediaType.APPLICATION_JSON_VALUE, MediaTypes.HAL_JSON_VALUE})
@Tag(name = "Tickets", description = "Consulta de incidencias, listado paginado y creación de PQRS")
@ApiResponse(responseCode = "400", description = "Header X-API-Version ausente/no soportado o petición inválida",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "500", description = "Error inesperado del servidor",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
public class TicketController {

    static final String REL_CREAR_PQRS = "crear-pqrs";
    static final String REL_TICKET = "ticket";
    static final String REL_ESTADO = "estado";
    static final String REL_COLECCION = "tickets";

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // ------------------------------------------------------------------ GET listado paginado

    @GetMapping(headers = ApiVersion.ANY)
    @Operation(
            summary = "Listar tickets (paginado)",
            description = "Devuelve una página de tickets. Parámetros: `page` (0-based), `size` (máx. 50) y `sort` "
                    + "(ej. `sort=id,desc`). Incluye metadatos de paginación y enlaces HATEOAS."
    )
    @ApiResponse(responseCode = "200", description = "Página de tickets")
    public ResponseEntity<PagedModel<EntityModel<TicketResponse>>> listarTickets(
            @ParameterObject @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @Parameter(hidden = true) PagedResourcesAssembler<TicketResponse> assembler) {

        Page<TicketResponse> page = ticketService.listarTickets(pageable);
        PagedModel<EntityModel<TicketResponse>> model = assembler.toModel(page, this::toModel);
        model.add(crearPqrsLink());
        return ResponseEntity.ok(model);
    }

    // ------------------------------------------------------------------ GET detalle (todas las versiones)

    @GetMapping(value = "/{id}", headers = ApiVersion.ANY)
    @Operation(
            summary = "Consultar el detalle de un ticket",
            description = "Devuelve el detalle completo de un ticket de cualquier tipo (INCIDENCIA o PQRS). "
                    + "Es el recurso canónico al que apuntan los enlaces `self` y el header `Location`. "
                    + "La respuesta se cachea en Redis."
    )
    @ApiResponse(responseCode = "200", description = "Ticket encontrado",
            content = @Content(schema = @Schema(implementation = TicketResponse.class)))
    @ApiResponse(responseCode = "404", description = "Ticket no encontrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EntityModel<TicketResponse>> obtenerTicket(
            @Parameter(description = "Identificador del ticket", example = "3") @PathVariable Long id) {

        TicketResponse ticket = ticketService.obtenerTicket(id);
        return ResponseEntity.ok(toModel(ticket));
    }

    // ------------------------------------------------------------------ GET estado v1

    @GetMapping(value = "/{id}/estado", headers = ApiVersion.V1)
    @Operation(
            summary = "Consultar estado de un ticket de incidencia (v1)",
            description = "Devuelve el estado actual de un ticket de atención a incidencias "
                    + "de un cliente de servicios de internet o televisión. Cacheado en Redis."
    )
    @ApiResponse(responseCode = "200", description = "Estado del ticket encontrado",
            content = @Content(schema = @Schema(implementation = EstadoTicketResponse.class)))
    @ApiResponse(responseCode = "404", description = "Ticket de incidencia no encontrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EntityModel<EstadoTicketResponse>> consultarEstado(
            @Parameter(description = "Identificador del ticket de incidencia", example = "1") @PathVariable Long id) {

        EstadoTicketResponse estado = ticketService.consultarEstadoIncidencia(id);
        return ResponseEntity.ok(toEstadoModel(id, estado));
    }

    // ------------------------------------------------------------------ GET estado v2

    @GetMapping(value = "/{id}/estado", headers = ApiVersion.V2)
    @Operation(
            summary = "Consultar estado de un ticket de incidencia (v2)",
            description = "Igual que v1, pero agrega `descripcionEstado`, `finalizado` y `horasDesdeCreacion`."
    )
    @ApiResponse(responseCode = "200", description = "Estado del ticket encontrado",
            content = @Content(schema = @Schema(implementation = EstadoTicketV2Response.class)))
    @ApiResponse(responseCode = "404", description = "Ticket de incidencia no encontrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EntityModel<EstadoTicketV2Response>> consultarEstadoV2(
            @Parameter(description = "Identificador del ticket de incidencia", example = "1") @PathVariable Long id) {

        EstadoTicketV2Response estado = ticketService.consultarEstadoIncidenciaV2(id);
        return ResponseEntity.ok(toEstadoModel(id, estado));
    }

    // ------------------------------------------------------------------ POST PQRS (todas las versiones)

    @PostMapping(value = "/pqrs", consumes = MediaType.APPLICATION_JSON_VALUE, headers = ApiVersion.ANY)
    @Operation(
            summary = "Crear un ticket PQRS",
            description = "Registra un nuevo ticket de tipo PQRS (Petición, Queja, Reclamo o Sugerencia) "
                    + "para servicios de telecomunicaciones. Responde 201 con el header `Location` del nuevo recurso. "
                    + "Invalida la caché de consultas para mantener consistencia."
    )
    @ApiResponse(responseCode = "201", description = "Ticket PQRS creado",
            content = @Content(schema = @Schema(implementation = TicketResponse.class)))
    @ApiResponse(responseCode = "404", description = "Cliente o servicio no encontrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type distinto de application/json",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Cliente o servicio inactivo (regla de negocio)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EntityModel<TicketResponse>> crearPqrs(@Valid @RequestBody CrearPqrsRequest request) {

        TicketResponse creado = ticketService.crearPqrs(request);
        EntityModel<TicketResponse> model = toModel(creado);

        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    // ------------------------------------------------------------------ HATEOAS

    private EntityModel<TicketResponse> toModel(TicketResponse ticket) {
        EntityModel<TicketResponse> model = EntityModel.of(ticket,
                linkTo(methodOn(TicketController.class).obtenerTicket(ticket.getId())).withSelfRel());

        if (ticket.getTipo() == TipoTicket.INCIDENCIA) {
            model.add(linkTo(methodOn(TicketController.class).consultarEstado(ticket.getId())).withRel(REL_ESTADO));
        }
        model.add(crearPqrsLink());
        model.add(coleccionLink());
        return model;
    }

    private <T extends EstadoTicketResponse> EntityModel<T> toEstadoModel(Long id, T estado) {
        return EntityModel.of(estado,
                linkTo(methodOn(TicketController.class).consultarEstado(id)).withSelfRel(),
                linkTo(methodOn(TicketController.class).obtenerTicket(id)).withRel(REL_TICKET),
                crearPqrsLink(),
                coleccionLink());
    }

    private Link crearPqrsLink() {
        return linkTo(methodOn(TicketController.class).crearPqrs(null)).withRel(REL_CREAR_PQRS);
    }

    private Link coleccionLink() {
        return linkTo(TicketController.class).withRel(REL_COLECCION);
    }
}
