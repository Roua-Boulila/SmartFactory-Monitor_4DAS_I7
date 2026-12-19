package com.example.spare_parts_service.controller;

import com.example.spare_parts_service.dto.piece.PieceRequest;
import com.example.spare_parts_service.dto.piece.PieceResponse;
import com.example.spare_parts_service.service.PieceService;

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
@RequestMapping("/api/v1/pieces")
@Tag(
        name = "Gestion des pièces",
        description = "API pour gérer les pièces de rechange et consulter leur stock"
)
public class PieceController {

    private final PieceService pieceService;

    public PieceController(PieceService pieceService) {
        this.pieceService = pieceService;
    }

    @Operation(
            summary = "Lister les pièces",
            description = "Retourne toutes les pièces avec leur stock physique, réservé et disponible."
    )
    @ApiResponse(responseCode = "200", description = "Liste des pièces")
    @GetMapping
    public ResponseEntity<List<PieceResponse>> getAllPieces() {
        return ResponseEntity.ok(pieceService.getAllPieces());
    }

    @Operation(
            summary = "Lister les pièces en stock faible",
            description = "Retourne les pièces dont le stock disponible (stock - réservé) est inférieur ou égal au seuil minimum."
    )
    @ApiResponse(responseCode = "200", description = "Pièces en stock faible")
    @GetMapping("/stock-faible")
    public ResponseEntity<List<PieceResponse>> getPiecesEnStockFaible() {
        return ResponseEntity.ok(pieceService.getPiecesEnStockFaible());
    }

    @Operation(
            summary = "Consulter une pièce",
            description = "Retourne une pièce à partir de son identifiant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pièce trouvée"),
            @ApiResponse(responseCode = "400", description = "Identifiant invalide",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pièce introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PieceResponse> getPieceById(@PathVariable Long id) {
        return ResponseEntity.ok(pieceService.getPieceById(id));
    }

    @Operation(
            summary = "Créer une pièce",
            description = "Crée une pièce. Si quantiteEnStock est supérieure à 0, un mouvement ENTREE « Stock initial » est enregistré automatiquement."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pièce créée (en-tête Location renseigné)"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Référence déjà utilisée",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<PieceResponse> createPiece(
            @Valid @RequestBody PieceRequest request) {

        PieceResponse response = pieceService.createPiece(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Operation(
            summary = "Modifier une pièce",
            description = "Modifie la référence, le nom, le prix et le seuil minimum. Le stock n'est pas modifié ici (utiliser les mouvements)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pièce modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pièce introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Référence déjà utilisée par une autre pièce",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<PieceResponse> updatePiece(
            @PathVariable Long id,
            @Valid @RequestBody PieceRequest request) {

        return ResponseEntity.ok(pieceService.updatePiece(id, request));
    }

    @Operation(
            summary = "Supprimer une pièce",
            description = "Supprime une pièce uniquement si elle n'a aucun mouvement ni aucune réservation."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pièce supprimée"),
            @ApiResponse(responseCode = "404", description = "Pièce introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Pièce avec historique : suppression refusée",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePiece(@PathVariable Long id) {

        pieceService.deletePiece(id);

        return ResponseEntity.noContent().build();
    }
}
