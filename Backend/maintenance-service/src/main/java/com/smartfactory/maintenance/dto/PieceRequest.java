package com.smartfactory.maintenance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PieceRequest(
        @NotNull Long idPiece,
        @Positive int quantite) {
}
