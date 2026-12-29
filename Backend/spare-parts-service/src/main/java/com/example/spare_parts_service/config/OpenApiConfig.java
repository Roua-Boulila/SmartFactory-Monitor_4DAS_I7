package com.example.spare_parts_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;



@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sparePartsOpenAPI() {
        return new OpenAPI()



                // Serveurs relatifs : le navigateur reste sur le même hôte et le même port
                .addServersItem(new Server()
                        .url("/spare-parts-service")
                        .description("Via la Gateway (8080)"))
                .addServersItem(new Server()
                        .url("/")
                        .description("Direct (8086)"))
                .info(new Info()
                        .title("spare-parts-service")
                        .version("v1")
                        .description("""
                                Microservice SmartFactory Monitor : gestion des pièces de rechange.
                                Stock physique, stock réservé, mouvements de stock et réservations liées aux interventions.
                                Les erreurs sont renvoyées au format Problem Details (application/problem+json).
                                """));

    }

}