package com.smartfactory.alertservice.client;

/**
 * DTO léger représentant une machine reçue depuis machine-service.
 */
public record MachineDTO(
        Long id,
        String name,
        String reference,
        String description,
        String location,
        String status
) {}
