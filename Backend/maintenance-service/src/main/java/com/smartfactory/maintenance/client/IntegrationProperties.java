package com.smartfactory.maintenance.client;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Interrupteurs des integrations REST (app.integrations.*). Le profil dev les desactive pour travailler
 * seul tant que les autres microservices ne sont pas prets.
 */
@ConfigurationProperties(prefix = "app.integrations")
public record IntegrationProperties(
        @DefaultValue("true") boolean machine,
        @DefaultValue("true") boolean user,
        @DefaultValue("true") boolean spareParts) {
}
