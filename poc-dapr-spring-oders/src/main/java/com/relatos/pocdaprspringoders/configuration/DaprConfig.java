package com.relatos.pocdaprspringoders.configuration;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

// orders-service/src/main/java/.../DaprConfig.java
@Configuration
public class DaprConfig {

    @Bean
    public RestTemplate daprRestTemplate(RestTemplateBuilder builder) {
        // Dapr corre como sidecar en el mismo contenedor -> localhost
        // Puerto HTTP por defecto: 3500 (lo vamos a fijar luego en docker-compose)
        return builder
                .rootUri("http://localhost:3500")
                .build();
    }
}