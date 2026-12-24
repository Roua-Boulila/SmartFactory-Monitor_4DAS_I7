package com.smartfactory.maintenance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ReportRequest(
        @NotBlank @Size(max = 1000) String resume,
        @Size(max = 2000) String actionsRealisees,
        @NotNull @PositiveOrZero Integer dureeMinutes) {
}
