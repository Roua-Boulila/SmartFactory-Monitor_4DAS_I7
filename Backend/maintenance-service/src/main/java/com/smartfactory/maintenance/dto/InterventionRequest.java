package com.smartfactory.maintenance.dto;

import com.smartfactory.maintenance.domain.PrioriteIntervention;
import com.smartfactory.maintenance.domain.TypeIntervention;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Donnees pour planifier une intervention")
public record InterventionRequest(
        @Schema(description = "Id de la machine (Machine Service)", example = "1")
        @NotNull Long idMachine,

        @Schema(description = "Id de l'alerte a l'origine de l'intervention (facultatif, unique)", example = "12")
        Long idAlerte,

        @Schema(example = "Remplacer le roulement du convoyeur")
        @NotBlank @Size(max = 150) String titre,

        @Size(max = 1000) String description,

        @NotNull TypeIntervention type,

        @NotNull PrioriteIntervention priorite,

        @Schema(description = "Date de debut prevue (yyyy-MM-dd)", example = "2026-12-10")
        LocalDate datePlanifiee,

        @Schema(description = "Pieces de rechange necessaires (facultatif)")
        @Valid List<PieceRequest> pieces) {
}
