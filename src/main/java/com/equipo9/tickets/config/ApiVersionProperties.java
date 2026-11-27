package com.equipo9.tickets.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Versiones de la API configurables en application.yml (api.version.*).
 * El nombre del header es fijo: {@link ApiVersion#HEADER}.
 */
@ConfigurationProperties(prefix = "api.version")
public class ApiVersionProperties {

    private String current = "2";
    private List<String> supported = new ArrayList<>(List.of("1", "2"));

    public String getHeader() {
        return ApiVersion.HEADER;
    }

    public String getCurrent() {
        return current;
    }

    public void setCurrent(String current) {
        this.current = current;
    }

    public List<String> getSupported() {
        return supported;
    }

    public void setSupported(List<String> supported) {
        this.supported = supported;
    }
}
