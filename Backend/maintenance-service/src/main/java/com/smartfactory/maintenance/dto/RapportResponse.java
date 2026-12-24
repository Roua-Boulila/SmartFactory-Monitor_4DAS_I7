package com.smartfactory.maintenance.dto;

import java.time.LocalDateTime;

public record RapportResponse(String resume, String actionsRealisees, int dureeMinutes,
                              LocalDateTime dateCreation) {
}
