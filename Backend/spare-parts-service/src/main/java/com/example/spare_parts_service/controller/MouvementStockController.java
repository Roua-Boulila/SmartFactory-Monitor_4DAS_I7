package com.example.spare_parts_service.controller;

import com.example.spare_parts_service.dto.mouvement.MouvementStockRequest;
import com.example.spare_parts_service.dto.mouvement.MouvementStockResponse;
import com.example.spare_parts_service.service.MouvementStockService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/mouvements")
@Tag(
        name = "Mouvements de stock",
        description = "Suivi des entrées, sorties et ajustements du stock des pièces de rechange. L'historique n'est ni modifiable ni supprimable (traçabilité)."
)
public class MouvementStockController {

    private final MouvementStockService mouvementStockService;

    public MouvementStockController(MouvementStockService mouvementStockService) {
        this.mouvementStockService = mouvementStockService;
    }

    @Operation(
            summary = "Consulter tous les mouvements",
            description = "Retourne l'historique des mouvements de stock enregistrés dans le système."
    )
    @ApiResponse(responseCode = "200", description = "Liste des mouvements")
    @GetMapping
    public ResponseEntity<List<MouvementStockResponse>> getAllMouvements() {
        return ResponseEntity.ok(mouvementStockService.getAllMouvements());
    }

    @Operation(
            summary = "Consulter un mouvement",
            description = "Retourne les détails d'un mouvement de stock à partir de son identifiant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mouvement trouvé"),
            @ApiResponse(responseCode = "404", description = "Mouvement introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<MouvementStockResponse> getMouvementById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                mouvementStockService.getMouvementById(id)
        );
    }

    @Operation(
            summary = "Enregistrer un mouvement de stock",
            description = """
                    Enregistre une entrée, une sortie manuelle ou un ajustement et met à jour le stock physique.
                    Une SORTIE ou un AJUSTEMENT de type DIMINUTION est refusé (409) s'il dépasse le stock disponible
                    ou fait passer le stock sous la quantité réservée.
                    sensAjustement est obligatoire pour un AJUSTEMENT et interdit pour ENTREE et SORTIE.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mouvement enregistré (en-tête Location renseigné)"),
            @ApiResponse(responseCode = "400", description = "Données invalides (quantité <= 0, sens manquant ou interdit)",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pièce introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Stock disponible insuffisant",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<MouvementStockResponse> createMouvement(
            @Valid @RequestBody MouvementStockRequest request) {

        MouvementStockResponse response =
                mouvementStockService.createMouvement(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }
}
