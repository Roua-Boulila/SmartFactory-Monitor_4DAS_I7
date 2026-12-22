package com.smartfactory.maintenance.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI maintenanceOpenAPI() {
        return new OpenAPI()
                // Adresses relatives, comme les autres services : le navigateur reste sur le meme hote et port
                .addServersItem(new Server().url("/maintenance-service").description("Via la Gateway (8080)"))
                .addServersItem(new Server().url("/").description("Direct (8085)"))
                .info(new Info()
                        .title("SmartFactory Monitor - Maintenance Service")
                        .description("Planification des interventions de maintenance, affectation des techniciens "
                                + "et suivi jusqu'a la cloture.")
                        .version("1.0.0"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
