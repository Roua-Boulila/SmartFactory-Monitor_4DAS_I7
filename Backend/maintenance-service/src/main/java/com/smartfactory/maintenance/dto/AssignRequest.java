package com.smartfactory.maintenance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record AssignRequest(
        @Schema(description = "Id du technicien (User Service)", example = "7")
        @NotNull Long idTechnicien) {
}
