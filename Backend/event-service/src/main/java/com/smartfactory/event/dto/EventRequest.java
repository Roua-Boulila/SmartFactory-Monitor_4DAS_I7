package com.smartfactory.event.dto;

import com.smartfactory.event.model.EventType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EventRequest(
        @NotNull(message = "machineId est obligatoire")
        Long machineId,

        @NotNull(message = "type est obligatoire (TEMPERATURE, VIBRATION, PRESSURE, MACHINE_STATUS)")
        EventType type,

        @NotNull(message = "value est obligatoire")
        Double value,

        @Size(max = 20, message = "unit: 20 caracteres maximum")
        String unit,

        // Optionnel : si absent, on prend la date du serveur
        LocalDateTime timestamp
) {
}
