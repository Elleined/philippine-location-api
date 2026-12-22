package com.elleined.philippine_location_api.config;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CORSConfigTest {

    @Test
    void addCorsMappingsRegistersOriginsGetMethodAndMaxAge() {
        String[] origins = {"http://localhost:3000", "http://localhost:5173"};
        CORSConfig config = new CORSConfig(origins);

        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);
        when(registry.addMapping("/**")).thenReturn(registration);
        when(registration.allowedOrigins(origins)).thenReturn(registration);
        when(registration.allowedMethods("GET")).thenReturn(registration);
        when(registration.maxAge(3600)).thenReturn(registration);

        config.addCorsMappings(registry);

        verify(registry).addMapping("/**");
        verify(registration).allowedOrigins(origins);
        verify(registration).allowedMethods("GET");
        verify(registration).maxAge(3600);
    }

    @Test
    void addCorsMappingsProducesExpectedCorsConfiguration() {
        String[] origins = {"http://localhost:4200"};
        CORSConfig config = new CORSConfig(origins);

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
