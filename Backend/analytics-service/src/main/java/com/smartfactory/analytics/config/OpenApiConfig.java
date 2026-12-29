package com.smartfactory.analytics.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration Swagger/OpenAPI pour analytics-service.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI analyticsServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Analytics Service API")
                        .description("API de statistiques et d'analyse pour SmartFactory Monitor. " +
                                "Ce service centralise les métriques et indicateurs de tous les microservices " +
                                "(machines, événements, alertes, pièces de rechange).")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Équipe SmartFactory Monitor")
                                .email("support@smartfactory.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .externalDocs(new ExternalDocumentation()
                        .description("Documentation complète SmartFactory Monitor")
                        .url("https://github.com/smartfactory/monitor/wiki"));
    }
}
