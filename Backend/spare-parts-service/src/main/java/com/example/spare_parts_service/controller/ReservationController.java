package com.example.spare_parts_service.controller;

import com.example.spare_parts_service.dto.reservation.ReservationRequest;
import com.example.spare_parts_service.dto.reservation.ReservationResponse;
import com.example.spare_parts_service.service.ReservationService;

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
@RequestMapping("/api/v1/reservations")
@Tag(
        name = "Réservations",
        description = "Gestion des réservations de pièces de rechange liées aux interventions (appelée par maintenance-service)"
)
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(
            summary = "Lister les réservations",
            description = "Retourne toutes les réservations. Le filtre facultatif interventionId retourne celles d'une intervention précise."
    )
    @ApiResponse(responseCode = "200", description = "Liste des réservations")
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAllReservations(
            @RequestParam(required = false) Long interventionId) {

        if (interventionId != null) {
            return ResponseEntity.ok(
                    reservationService.getReservationsByIntervention(interventionId)
            );
        }

        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @Operation(
            summary = "Consulter une réservation",
            description = "Retourne les détails d'une réservation à partir de son identifiant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservationService.getReservationById(id)
        );
    }

    @Operation(
            summary = "Créer une réservation",
            description = """
                    Réserve une quantité de pièces pour une intervention.
                    Corps : pieceId, interventionId, quantite.
                    Deux causes de 409 distinctes : stock disponible insuffisant, ou réservation active déjà existante
                    pour cette pièce et cette intervention.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation créée (en-tête Location renseigné)"),
            @ApiResponse(responseCode = "400", description = "Données invalides (quantité <= 0, champ manquant)",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pièce introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Stock disponible insuffisant, ou réservation active déjà existante",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request) {

        ReservationResponse response =
                reservationService.createReservation(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Operation(
            summary = "Annuler une réservation",
            description = "Annule une réservation au statut RESERVEE et libère la quantité réservée. Le stock physique ne change pas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation annulée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Réservation déjà consommée ou annulée",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}/annuler")
    public ResponseEntity<ReservationResponse> cancelReservation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservationService.cancelReservation(id)
        );
    }

    @Operation(
            summary = "Consommer une réservation",
            description = "Consomme une réservation au statut RESERVEE : le stock physique et le stock réservé diminuent, et un mouvement SORTIE est enregistré."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation consommée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Réservation déjà consommée ou annulée",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}/consommer")
    public ResponseEntity<ReservationResponse> consumeReservation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservationService.consumeReservation(id)
        );
    }
}
