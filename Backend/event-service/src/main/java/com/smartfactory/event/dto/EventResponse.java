package com.smartfactory.event.dto;

import com.smartfactory.event.model.EventStatus;
import com.smartfactory.event.model.EventType;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        Long sensorId,
        Long machineId,
        EventType type,
        String unit,
        Double value,
        LocalDateTime timestamp,
        EventStatus status
) {
}
