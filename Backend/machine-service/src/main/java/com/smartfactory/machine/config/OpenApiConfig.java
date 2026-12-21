package com.smartfactory.machine.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration OpenAPI/Swagger pour la documentation de l'API
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8082}")
    private String serverPort;

    @Bean
    public OpenAPI machineServiceOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:" + serverPort);
        localServer.setDescription("Serveur local - Accès direct");

        Server gatewayServer = new Server();
        gatewayServer.setUrl("http://localhost:8080");
        gatewayServer.setDescription("Serveur via API Gateway");

        Contact contact = new Contact();
        contact.setName("Équipe SmartFactory Monitor");
        contact.setEmail("contact@smartfactory.com");

        Info info = new Info()
            .title("Machine Service API")
            .version("1.0.0")
            .description("API REST pour la gestion des machines dans le système SmartFactory Monitor. " +
                "Ce microservice permet de créer, consulter, modifier et supprimer des machines.")
            .contact(contact);

        return new OpenAPI()
            .info(info)
            .servers(List.of(localServer, gatewayServer));
    }
}
