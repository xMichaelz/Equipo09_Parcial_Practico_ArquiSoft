package com.equipo9.tickets.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String API_VERSION_HEADER = "X-API-Version";

    private final ApiVersionProperties apiVersionProperties;

    public OpenApiConfig(ApiVersionProperties apiVersionProperties) {
        this.apiVersionProperties = apiVersionProperties;
    }

    @Bean
    public OpenAPI ticketsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Tickets - Equipo 9")
                        .description("""
                                API REST para consulta de estado de tickets de incidencias \
                                y creación de tickets PQRS de telecomunicaciones.

                                Versionamiento: enviar el header **X-API-Version** (valor actual: 1).
                                Respuestas en JSON con enlaces HATEOAS.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo 9 - Arquitectura de Software")
                                .email("equipo9@estudiante.edu.co")))
                .components(new Components()
                        .addSecuritySchemes(API_VERSION_HEADER,
                                new SecurityScheme()
                                        .name(API_VERSION_HEADER)
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .description("Versión de la API (ej: 1)")))
                .addSecurityItem(new SecurityRequirement().addList(API_VERSION_HEADER));
    }

    @Bean
    public OperationCustomizer apiVersionHeaderCustomizer() {
        return (operation, handlerMethod) -> {
            Parameter versionParam = new Parameter()
                    .in("header")
                    .name(apiVersionProperties.getHeader())
                    .required(true)
                    .description("Versión de la API. Valor soportado: " + apiVersionProperties.getCurrent())
                    .schema(new StringSchema()._default(apiVersionProperties.getCurrent()));
            operation.addParametersItem(versionParam);
            return operation;
        };
    }
}
