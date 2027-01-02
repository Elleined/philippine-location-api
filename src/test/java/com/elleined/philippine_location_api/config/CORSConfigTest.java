package com.elleined.philippine_location_api.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CORSConfigTest {

    @Test
    void addCorsMappingsRegistersOriginsMethodsAndMaxAge() {
        List<String> origins = List.of("http://localhost:3000", "http://localhost:5173");
        List<String> methods = List.of("GET");
        CORSConfig config = new CORSConfig(origins, methods);

        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);
        when(registry.addMapping("/**")).thenReturn(registration);
        when(registration.allowedOrigins("http://localhost:3000", "http://localhost:5173")).thenReturn(registration);
        when(registration.allowedMethods("GET")).thenReturn(registration);
        when(registration.maxAge(3600)).thenReturn(registration);

        config.addCorsMappings(registry);

        verify(registry).addMapping("/**");
        verify(registration).allowedOrigins("http://localhost:3000", "http://localhost:5173");
        verify(registration).allowedMethods("GET");
        verify(registration).maxAge(3600);
    }

    @Test
    void addCorsMappingsProducesExpectedCorsConfiguration() {
        CORSConfig config = new CORSConfig(List.of("http://localhost:4200"), List.of("GET"));

        class TestableCorsRegistry extends CorsRegistry {
            Map<String, CorsConfiguration> configurations() {
                return getCorsConfigurations();
            }
        }

        TestableCorsRegistry registry = new TestableCorsRegistry();
        config.addCorsMappings(registry);

        CorsConfiguration cors = registry.configurations().get("/**");
        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).containsExactly("http://localhost:4200");
        assertThat(cors.getAllowedMethods()).containsExactly("GET");
        assertThat(cors.getMaxAge()).isEqualTo(3600L);
    }
}
