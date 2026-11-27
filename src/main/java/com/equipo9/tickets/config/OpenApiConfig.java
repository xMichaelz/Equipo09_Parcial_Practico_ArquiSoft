package com.equipo9.tickets.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Documentación OpenAPI 3 / Swagger UI.
 *
 * <p>Se publica un grupo por versión de la API (selector "Select a definition" en Swagger UI):</p>
 * <ul>
 *     <li>{@code /v3/api-docs/v1} – operaciones disponibles con {@code X-API-Version: 1}</li>
 *     <li>{@code /v3/api-docs/v2} – operaciones disponibles con {@code X-API-Version: 2}</li>
 * </ul>
 * En cada operación el header {@code X-API-Version} aparece como parámetro obligatorio con el valor del grupo.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ticketsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Tickets - Equipo 9")
                        .description("""
                                API REST para consulta de estado de tickets de incidencias \
                                y creación de tickets PQRS de telecomunicaciones.

                                * **Versionamiento:** header obligatorio `X-API-Version` (valores: 1, 2).
                                * **Formato:** todas las respuestas son JSON (HAL, `application/json`).
                                * **HATEOAS:** cada recurso incluye `_links` para navegar la API.
                                * **Paginación:** `GET /api/tickets?page=&size=&sort=`.
                                * **Caché:** consultas por id/estado cacheadas en Redis.
                                * **Observabilidad:** métricas en `/actuator/prometheus`.
                                * **Errores:** cuerpo JSON uniforme con `status`, `error`, `message`, `path`.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo 9 - Arquitectura de Software")
                                .email("equipo9@estudiante.edu.co")));
    }

    @Bean
    public GroupedOpenApi apiV1() {
        return versionGroup("1");
    }

    @Bean
    public GroupedOpenApi apiV2() {
        return versionGroup("2");
    }

    private GroupedOpenApi versionGroup(String version) {
        return GroupedOpenApi.builder()
                .group("v" + version)
                .displayName("API v" + version)
                .pathsToMatch("/api/**")
                .addOpenApiMethodFilter(method -> servesVersion(method, version))
                .addOperationCustomizer((operation, handlerMethod) -> documentVersionHeader(operation, version))
                .build();
    }

    /** Un método atiende la versión si declara {@code X-API-Version=<v>} o solo {@code X-API-Version}. */
    static boolean servesVersion(Method method, String version) {
        List<String> headers = new ArrayList<>();
        RequestMapping onClass = AnnotatedElementUtils.findMergedAnnotation(method.getDeclaringClass(), RequestMapping.class);
        RequestMapping onMethod = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
        if (onClass != null) {
            headers.addAll(Arrays.asList(onClass.headers()));
        }
        if (onMethod != null) {
            headers.addAll(Arrays.asList(onMethod.headers()));
        }
        return headers.stream()
                .map(h -> h.replace(" ", ""))
                .anyMatch(h -> h.equals(ApiVersion.ANY) || h.equals(ApiVersion.HEADER + "=" + version));
    }

    private Operation documentVersionHeader(Operation operation, String version) {
        if (operation.getParameters() != null) {
            operation.getParameters().removeIf(p ->
                    "header".equals(p.getIn()) && ApiVersion.HEADER.equalsIgnoreCase(p.getName()));
        }
        StringSchema schema = new StringSchema();
        schema.setDefault(version);
        schema.setEnum(List.of(version));
        operation.addParametersItem(new Parameter()
                .in("header")
                .name(ApiVersion.HEADER)
                .required(true)
                .description("Versión de la API (Custom Request Header)")
                .schema(schema));
        return operation;
    }
}
