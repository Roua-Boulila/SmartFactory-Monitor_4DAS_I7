package com.smartfactory.event.client;

/**
 * DTO léger représentant une machine reçue depuis machine-service.
 * Ne contient que les champs utilisés par event-service pour la validation.
 */
public record MachineDTO(
        Long id,
        String name,
        String reference,
        String location,
        String status
) {}
