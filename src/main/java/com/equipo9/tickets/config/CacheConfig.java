package com.equipo9.tickets.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Set;

/**
 * Caché local con Redis (punto 14).
 * Los perfiles h2/test usan {@code spring.cache.type=simple} y no cargan este manager.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_TICKET = "ticketById";
    public static final String CACHE_ESTADO_V1 = "estadoIncidenciaV1";
    public static final String CACHE_ESTADO_V2 = "estadoIncidenciaV2";

    @Bean
    @ConditionalOnProperty(name = "spring.cache.type", havingValue = "redis")
    public RedisCacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(60))
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(redisValueSerializer()));

        // Las cachés se declaran al arrancar y con estadísticas activas para que Actuator
        // exporte cache_gets_total{result="hit|miss"}, cache_puts_total, etc. a Prometheus (punto 13).
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .initialCacheNames(Set.of(CACHE_TICKET, CACHE_ESTADO_V1, CACHE_ESTADO_V2))
                .enableStatistics()
                .build();
    }

    /**
     * Serializador JSON de los valores cacheados. Incluye soporte de {@code java.time}
     * (los DTO tienen {@code LocalDateTime}) y guarda el tipo para poder deserializar.
     */
    public static GenericJackson2JsonRedisSerializer redisValueSerializer() {
        return new GenericJackson2JsonRedisSerializer().configure(mapper -> mapper
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES));
    }
}
