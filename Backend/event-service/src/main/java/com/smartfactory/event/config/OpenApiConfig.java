package com.smartfactory.event.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI eventOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server().url("/event-service").description("Via la Gateway (8080)"))
                .addServersItem(new Server().url("/").description("Direct (8083)"))
                .info(new Info().title("event-service").version("v1")
                        .description("Collecte et enregistrement des mesures des capteurs."));
    }
}
