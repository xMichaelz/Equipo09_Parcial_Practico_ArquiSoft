package com.equipo9.tickets;

import com.equipo9.tickets.config.ApiVersionProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ApiVersionProperties.class)
public class TicketsApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketsApiApplication.class, args);
    }
}
