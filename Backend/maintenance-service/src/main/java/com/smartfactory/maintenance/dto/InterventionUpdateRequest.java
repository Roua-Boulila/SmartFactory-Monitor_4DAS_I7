package com.smartfactory.maintenance.dto;

import com.smartfactory.maintenance.domain.PrioriteIntervention;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record InterventionUpdateRequest(
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 1000) String description,
        @NotNull PrioriteIntervention priorite,
        LocalDate datePlanifiee) {
}
