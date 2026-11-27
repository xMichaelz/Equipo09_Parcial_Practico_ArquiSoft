package com.equipo9.tickets.controller;

import com.equipo9.tickets.dto.CrearPqrsRequest;
import com.equipo9.tickets.dto.EstadoTicketResponse;
import com.equipo9.tickets.dto.TicketCreadoResponse;
import com.equipo9.tickets.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping(value = "/api/tickets", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Tickets", description = "Consulta de incidencias y creación de PQRS")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/{id}/estado")
    @Operation(
            summary = "Consultar estado de un ticket de incidencia",
            description = "Devuelve el estado actual de un ticket de atención a incidencias "
                    + "de un cliente de servicios de internet o televisión."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado del ticket encontrado",
                    content = @Content(schema = @Schema(implementation = EstadoTicketResponse.class))),
            @ApiResponse(responseCode = "400", description = "Header de versión ausente o inválido"),
            @ApiResponse(responseCode = "404", description = "Ticket de incidencia no encontrado")
    })
    public ResponseEntity<EntityModel<EstadoTicketResponse>> consultarEstado(
            @Parameter(description = "Identificador del ticket de incidencia", example = "1")
            @PathVariable Long id) {

        EstadoTicketResponse estado = ticketService.consultarEstadoIncidencia(id);
        EntityModel<EstadoTicketResponse> model = EntityModel.of(estado);

        Link self = linkTo(methodOn(TicketController.class).consultarEstado(id)).withSelfRel();
        Link crearPqrs = linkTo(methodOn(TicketController.class).crearPqrs(null)).withRel("crear-pqrs");
        model.add(self, crearPqrs);

        return ResponseEntity.ok(model);
    }

    @PostMapping(value = "/pqrs", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear un ticket PQRS",
            description = "Registra un nuevo ticket de tipo PQRS (Petición, Queja, Reclamo o Sugerencia) "
                    + "para servicios de telecomunicaciones."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ticket PQRS creado",
                    content = @Content(schema = @Schema(implementation = TicketCreadoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o header de versión incorrecto"),
            @ApiResponse(responseCode = "404", description = "Cliente o servicio no encontrado")
    })
    public ResponseEntity<EntityModel<TicketCreadoResponse>> crearPqrs(
            @Valid @RequestBody CrearPqrsRequest request) {

        TicketCreadoResponse creado = ticketService.crearPqrs(request);
        EntityModel<TicketCreadoResponse> model = EntityModel.of(creado);

        Link self = linkTo(methodOn(TicketController.class).crearPqrs(null))
                .slash(creado.getId())
                .withSelfRel();
        Link crearPqrs = linkTo(methodOn(TicketController.class).crearPqrs(null)).withRel("crear-pqrs");
        // Enlace de ejemplo hacia consulta de estado (aplica a tickets de incidencia)
        Link ejemploEstado = linkTo(methodOn(TicketController.class).consultarEstado(1L))
                .withRel("consultar-estado-incidencia");
        model.add(self, crearPqrs, ejemploEstado);

        return ResponseEntity.status(HttpStatus.CREATED).body(model);
    }
}
