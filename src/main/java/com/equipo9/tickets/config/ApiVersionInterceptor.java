package com.equipo9.tickets.config;

import com.equipo9.tickets.exception.UnsupportedApiVersionException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Versionamiento de la API mediante Custom Request Header (X-API-Version).
 */
@Component
public class ApiVersionInterceptor implements HandlerInterceptor {

    private final ApiVersionProperties properties;

    public ApiVersionInterceptor(ApiVersionProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String version = request.getHeader(properties.getHeader());

        if (version == null || version.isBlank()) {
            throw new UnsupportedApiVersionException(
                    "Debe enviar el header " + properties.getHeader() + " con una versión soportada. "
                            + "Versión actual: " + properties.getCurrent()
            );
        }

        if (!properties.getSupported().contains(version.trim())) {
            throw new UnsupportedApiVersionException(
                    "Versión de API no soportada: '" + version + "'. "
                            + "Versiones válidas: " + properties.getSupported()
            );
        }

        response.setHeader(properties.getHeader(), version.trim());
        return true;
    }
}
