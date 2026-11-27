package com.equipo9.tickets.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración (Spring Boot + H2) que verifican los requisitos 1 a 8 del parcial.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketApiIntegrationTest {

    private static final String V = "X-API-Version";

    private static final String PQRS_VALIDA = """
            {
              "clienteId": 1,
              "servicioId": 2,
              "categoriaPqrs": "RECLAMO",
              "asunto": "Cobro doble",
              "descripcion": "Se facturó dos veces el mismo mes.",
              "prioridad": "ALTA",
              "canal": "APP"
            }
            """;

    @Autowired
    private MockMvc mvc;

    // ------------------------------------------------------------------ Puntos 1-3

    @Nested
    @DisplayName("Puntos 1-3: GET estado, POST PQRS y base de datos relacional")
    class Funcionalidad {

        @Test
        void getEstadoIncidencia_devuelveDatosDeLasTresEntidades() throws Exception {
            mvc.perform(get("/api/tickets/1/estado").header(V, "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.numero").value("INC-2026-0001"))
                    .andExpect(jsonPath("$.tipo").value("INCIDENCIA"))
                    .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                    .andExpect(jsonPath("$.cliente.nombre").value("Ana María Rojas"))
                    .andExpect(jsonPath("$.servicio.tipo").value("INTERNET"));
        }

        @Test
        void postPqrs_persisteYSePuedeConsultar() throws Exception {
            MvcResult result = mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(PQRS_VALIDA))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.tipo").value("PQRS"))
                    .andExpect(jsonPath("$.estado").value("ABIERTO"))
                    .andExpect(jsonPath("$.categoriaPqrs").value("RECLAMO"))
                    .andExpect(jsonPath("$.numero").value(startsWith("PQRS-")))
                    .andReturn();

            String location = result.getResponse().getHeader("Location");
            mvc.perform(get(location).header(V, "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asunto").value("Cobro doble"))
                    .andExpect(jsonPath("$.servicio.codigo").value("TV-200"));
        }
    }

    // ------------------------------------------------------------------ Punto 4

    @Nested
    @DisplayName("Punto 4: documentación OpenAPI / Swagger")
    class OpenApi {

        @Test
        void especificacionV1_documentaEndpointsYHeader() throws Exception {
            mvc.perform(get("/v3/api-docs/v1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.openapi").value(startsWith("3.")))
                    .andExpect(jsonPath("$.paths['/api/tickets/{id}/estado'].get").exists())
                    .andExpect(jsonPath("$.paths['/api/tickets/pqrs'].post").exists())
                    .andExpect(jsonPath("$.paths['/api/tickets/{id}'].get").exists())
                    .andExpect(jsonPath("$.paths['/api/tickets/{id}/estado'].get.parameters[?(@.name=='X-API-Version')].required")
                            .value(contains(true)))
                    .andExpect(jsonPath("$.paths['/api/tickets/pqrs'].post.responses['201']").exists())
                    .andExpect(jsonPath("$.paths['/api/tickets/pqrs'].post.responses['422']").exists())
                    .andExpect(jsonPath("$.components.schemas.EstadoTicketV1").exists());
        }

        @Test
        void especificacionV2_documentaEstadoExtendido() throws Exception {
            mvc.perform(get("/v3/api-docs/v2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths['/api/tickets/{id}/estado'].get.summary").value(containsString("v2")))
                    .andExpect(jsonPath("$.components.schemas.EstadoTicketV2.properties.descripcionEstado").exists());
        }

        @Test
        void listadoPaginado_documentaPageSizeSort() throws Exception {
            mvc.perform(get("/v3/api-docs/v1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths['/api/tickets'].get.parameters[*].name",
                            hasItems("page", "size", "sort", "X-API-Version")))
                    .andExpect(jsonPath("$.paths['/api/tickets'].get.parameters[*].name",
                            not(hasItems("assembler", "pageable"))));
        }

        @Test
        void swaggerUiDisponible() throws Exception {
            mvc.perform(get("/swagger-ui/index.html"))
                    .andExpect(status().isOk());
        }
    }

    // ------------------------------------------------------------------ Punto 5

    @Nested
    @DisplayName("Punto 5: respuestas en formato JSON")
    class FormatoJson {

        @Test
        void respuestaExitosa_esJson() throws Exception {
            mvc.perform(get("/api/tickets/1/estado").header(V, "1"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.creadoEn").isString());
        }

        @Test
        void respuestaDeError_esJsonConEstructuraUniforme() throws Exception {
            mvc.perform(get("/api/tickets/999/estado").header(V, "1"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.error").value("Not Found"))
                    .andExpect(jsonPath("$.message").isString())
                    .andExpect(jsonPath("$.path").value("/api/tickets/999/estado"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        void errorDeVersion_tambienEsJson() throws Exception {
            mvc.perform(get("/api/tickets/1/estado"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value(400));
        }
    }

    // ------------------------------------------------------------------ Punto 6

    @Nested
    @DisplayName("Punto 6: versionamiento con Custom Request Header")
    class Versionamiento {

        @Test
        void sinHeader_400() throws Exception {
            mvc.perform(get("/api/tickets/1/estado"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Unsupported API Version"))
                    .andExpect(jsonPath("$.message").value(containsString("X-API-Version")));
        }

        @Test
        void versionNoSoportada_400() throws Exception {
            mvc.perform(get("/api/tickets/1/estado").header(V, "9"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(containsString("no soportada")));
        }

        @Test
        void v1_respuestaBasica_yEcoDelHeader() throws Exception {
            mvc.perform(get("/api/tickets/1/estado").header(V, "1"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(V, "1"))
                    .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                    .andExpect(jsonPath("$.descripcionEstado").doesNotExist());
        }

        @Test
        void v2_respuestaExtendida() throws Exception {
            mvc.perform(get("/api/tickets/4/estado").header(V, "2"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(V, "2"))
                    .andExpect(jsonPath("$.estado").value("RESUELTO"))
                    .andExpect(jsonPath("$.descripcionEstado").isString())
                    .andExpect(jsonPath("$.finalizado").value(true))
                    .andExpect(jsonPath("$.horasDesdeCreacion").isNumber());
        }

        @Test
        void endpointsSinCambios_aceptanAmbasVersiones() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "2")
                            .contentType(MediaType.APPLICATION_JSON).content(PQRS_VALIDA))
                    .andExpect(status().isCreated());
        }

        @Test
        void rutasFueraDeApi_noExigenHeader() throws Exception {
            mvc.perform(get("/v3/api-docs/v1")).andExpect(status().isOk());
        }
    }

    // ------------------------------------------------------------------ Punto 7

    @Nested
    @DisplayName("Punto 7: HATEOAS")
    class Hateoas {

        @Test
        void estado_incluyeEnlacesNavegables() throws Exception {
            mvc.perform(get("/api/tickets/1/estado").header(V, "1"))
                    .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/tickets/1/estado")))
                    .andExpect(jsonPath("$._links.ticket.href").value(endsWith("/api/tickets/1")))
                    .andExpect(jsonPath("$._links.crear-pqrs.href").value(endsWith("/api/tickets/pqrs")));
        }

        @Test
        void detalleIncidencia_enlazaAlEstado() throws Exception {
            mvc.perform(get("/api/tickets/2").header(V, "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/tickets/2")))
                    .andExpect(jsonPath("$._links.estado.href").value(endsWith("/api/tickets/2/estado")));
        }

        @Test
        void detallePqrs_noOfreceEnlaceDeEstadoDeIncidencia() throws Exception {
            mvc.perform(get("/api/tickets/3").header(V, "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tipo").value("PQRS"))
                    .andExpect(jsonPath("$._links.self").exists())
                    .andExpect(jsonPath("$._links.estado").doesNotExist());
        }

        @Test
        void postPqrs_selfYLocationApuntanAlRecursoCreado() throws Exception {
            MvcResult result = mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(PQRS_VALIDA))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", matchesPattern(".*/api/tickets/\\d+$")))
                    .andReturn();

            String location = result.getResponse().getHeader("Location");
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(PQRS_VALIDA))
                    .andExpect(jsonPath("$._links.self.href").value(not(location)));

            // El enlace self del recurso creado debe resolverse con 200
            mvc.perform(get(location).header(V, "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._links.self.href").value(location));
        }
    }

    // ------------------------------------------------------------------ Punto 8

    @Nested
    @DisplayName("Punto 8: códigos de estado HTTP")
    class CodigosHttp {

        @Test
        void ok200() throws Exception {
            mvc.perform(get("/api/tickets/1").header(V, "1")).andExpect(status().isOk());
        }

        @Test
        void created201() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(PQRS_VALIDA))
                    .andExpect(status().isCreated())
                    .andExpect(header().exists("Location"));
        }

        @Test
        void badRequest400_validacion() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON).content("{\"clienteId\": 1}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Validation Failed"))
                    .andExpect(jsonPath("$.details", hasSize(4)));
        }

        @Test
        void badRequest400_jsonMalFormado() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON).content("{ no es json"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void badRequest400_enumInvalido() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(PQRS_VALIDA.replace("RECLAMO", "FELICITACION")))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void badRequest400_idNoNumerico() throws Exception {
            mvc.perform(get("/api/tickets/abc/estado").header(V, "1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(containsString("id")));
        }

        @Test
        void notFound404_ticketInexistente() throws Exception {
            mvc.perform(get("/api/tickets/999").header(V, "1")).andExpect(status().isNotFound());
        }

        @Test
        void notFound404_estadoDeUnTicketPqrs() throws Exception {
            mvc.perform(get("/api/tickets/3/estado").header(V, "1")).andExpect(status().isNotFound());
        }

        @Test
        void notFound404_clienteInexistente() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(PQRS_VALIDA.replace("\"clienteId\": 1", "\"clienteId\": 999")))
                    .andExpect(status().isNotFound());
        }

        @Test
        void notFound404_rutaInexistente() throws Exception {
            mvc.perform(get("/api/no-existe").header(V, "1"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }

        @Test
        void methodNotAllowed405() throws Exception {
            mvc.perform(delete("/api/tickets/1").header(V, "1"))
                    .andExpect(status().isMethodNotAllowed());
        }

        @Test
        void notAcceptable406() throws Exception {
            mvc.perform(get("/api/tickets/1").header(V, "1").accept(MediaType.APPLICATION_XML))
                    .andExpect(status().isNotAcceptable())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }

        @Test
        void unsupportedMediaType415() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.TEXT_PLAIN).content("hola"))
                    .andExpect(status().isUnsupportedMediaType());
        }

        @Test
        void unprocessableEntity422_clienteInactivo() throws Exception {
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(PQRS_VALIDA.replace("\"clienteId\": 1", "\"clienteId\": 4")))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.message").value(containsString("no está activo")));
        }
    }

    // ------------------------------------------------------------------ Puntos 13-14 (parcial)

    @Nested
    @DisplayName("Punto 13: observabilidad (Actuator / Prometheus)")
    class Observabilidad {

        @Test
        void prometheusExponeMetricas() throws Exception {
            mvc.perform(get("/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("jvm_memory_used_bytes")));
        }

        @Test
        void prometheusExponeHistogramaYMetricaDeNegocio() throws Exception {
            mvc.perform(get("/api/tickets/1/estado").header(V, "1")).andExpect(status().isOk());
            mvc.perform(post("/api/tickets/pqrs").header(V, "1")
                            .contentType(MediaType.APPLICATION_JSON).content(PQRS_VALIDA))
                    .andExpect(status().isCreated());

            mvc.perform(get("/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("http_server_requests_seconds_bucket")))
                    .andExpect(content().string(containsString("tickets_pqrs_creados_total")));
        }

        @Test
        void healthDisponible() throws Exception {
            mvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }
    }

    @Nested
    @DisplayName("Punto 14: paginación y caché en consultas")
    class PaginacionYCache {

        @Test
        void listadoPaginado_devuelveMetadatosYLinks() throws Exception {
            mvc.perform(get("/api/tickets").header(V, "1")
                            .param("page", "0")
                            .param("size", "2")
                            .param("sort", "id,asc"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._embedded.ticketResponseList", hasSize(2)))
                    .andExpect(jsonPath("$.page.size").value(2))
                    .andExpect(jsonPath("$.page.totalElements").value(greaterThanOrEqualTo(4)))
                    .andExpect(jsonPath("$.page.number").value(0))
                    .andExpect(jsonPath("$._links.self").exists())
                    .andExpect(jsonPath("$._links.crear-pqrs").exists());
        }

        @Test
        void listadoPaginado_segundaPagina() throws Exception {
            mvc.perform(get("/api/tickets").header(V, "1")
                            .param("page", "1")
                            .param("size", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.page.number").value(1))
                    .andExpect(jsonPath("$._links.prev").exists());
        }

        @Test
        void openApiDocumentaListado() throws Exception {
            mvc.perform(get("/v3/api-docs/v1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths['/api/tickets'].get").exists());
        }
    }
}
