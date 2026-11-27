package com.equipo9.tickets.config;

import com.equipo9.tickets.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Versionamiento de la API mediante Custom Request Header ({@code X-API-Version}).
 *
 * <p>Se ejecuta antes del enrutamiento de Spring MVC para todas las rutas {@code /api/**}:</p>
 * <ul>
 *     <li>Header ausente → 400 Bad Request (JSON).</li>
 *     <li>Versión no soportada → 400 Bad Request (JSON) con las versiones válidas.</li>
 *     <li>Versión válida → la petición continúa y la respuesta devuelve el mismo header.</li>
 * </ul>
 * El enrutamiento a la implementación de cada versión lo hacen los {@code @RequestMapping(headers = ...)}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class ApiVersionFilter extends OncePerRequestFilter {

    private final ApiVersionProperties properties;
    private final ObjectMapper objectMapper;

    public ApiVersionFilter(ApiVersionProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith(request.getContextPath() + "/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String version = request.getHeader(ApiVersion.HEADER);

        if (version == null || version.isBlank()) {
            reject(request, response, "Debe enviar el header " + ApiVersion.HEADER
                    + " con una versión soportada " + properties.getSupported()
                    + ". Versión actual: " + properties.getCurrent());
            return;
        }

        String normalized = version.trim();
        if (!properties.getSupported().contains(normalized)) {
            reject(request, response, "Versión de API no soportada: '" + normalized
                    + "'. Versiones válidas: " + properties.getSupported());
            return;
        }

        response.setHeader(ApiVersion.HEADER, normalized);
        chain.doFilter(request, response);
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Unsupported API Version",
                message,
                request.getRequestURI()
        );
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
