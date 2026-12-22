package com.smartfactory.maintenance.messaging;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Message du topic alert.created publie par l'Alert Service.
 * Seuls les champs utiles sont lus ; les autres sont ignores. "id" est accepte comme alias de "alertId".
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AlertCreatedEvent(
        @JsonAlias("id") Long alertId,
        Long machineId,
        String severity,
        String message) {
}
