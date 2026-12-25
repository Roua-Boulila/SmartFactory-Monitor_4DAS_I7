package com.smartfactory.alertservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI alertServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Alert Service API")
                        .description("""
                                Microservice de détection des anomalies et de gestion des alertes.
                                
                                **Responsable :** Hazem Haddad
                                
                                **Fonctionnalités :**
                                - CRUD complet des règles d'alerte (AlertRule)
                                - CRUD complet des alertes (Alert)
                                - Détection automatique des anomalies via Kafka (topic : telemetry.received)
                                - Publication des alertes créées via Kafka (topic : alert.created)
                                - Gestion du cycle de vie des alertes : ACTIVE → ACKNOWLEDGED → RESOLVED
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Hazem Haddad")
                                .email("hazem.haddad@smartfactory.local"))
                        .license(new License()
                                .name("Usage interne – Projet universitaire")
                                .url("https://github.com/smartfactory")))
                .servers(List.of(
                        new Server().url("/alert-service").description("Via la Gateway (8080)"),
                        new Server().url("/").description("Direct (8084)")
                ));
    }
}
