package com.smartfactory.maintenance.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReservationResponse(Long id, String statut) {
}
