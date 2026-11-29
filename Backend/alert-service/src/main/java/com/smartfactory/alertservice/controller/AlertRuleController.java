package com.smartfactory.alertservice.controller;

import com.smartfactory.alertservice.dto.request.AlertRuleRequest;
import com.smartfactory.alertservice.dto.response.AlertRuleResponse;
import com.smartfactory.alertservice.service.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alert-rules")
@RequiredArgsConstructor
@Tag(name = "Alert Rules", description = "Gestion des règles de déclenchement d'alertes")
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    // -------------------------------------------------------------------------
    // POST /api/v1/alert-rules
    // -------------------------------------------------------------------------
    @Operation(summary = "Créer une règle d'alerte",
               description = "Ajoute une nouvelle règle de détection des anomalies.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Règle créée avec succès",
                     content = @Content(schema = @Schema(implementation = AlertRuleResponse.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    @PostMapping
    public ResponseEntity<AlertRuleResponse> create(
            @Valid @RequestBody AlertRuleRequest request) {
        AlertRuleResponse response = alertRuleService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/alert-rules
    // -------------------------------------------------------------------------
    @Operation(summary = "Lister toutes les règles",
               description = "Retourne l'ensemble des règles d'alerte enregistrées.")
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping
    public ResponseEntity<List<AlertRuleResponse>> findAll() {
        return ResponseEntity.ok(alertRuleService.findAll());
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/alert-rules/enabled
    // -------------------------------------------------------------------------
    @Operation(summary = "Lister les règles activées",
               description = "Retourne uniquement les règles dont enabled = true.")
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping("/enabled")
    public ResponseEntity<List<AlertRuleResponse>> findEnabled() {
        return ResponseEntity.ok(alertRuleService.findEnabledRules());
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/alert-rules/{id}
    // -------------------------------------------------------------------------
    @Operation(summary = "Obtenir une règle par ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Règle trouvée",
                     content = @Content(schema = @Schema(implementation = AlertRuleResponse.class))),
        @ApiResponse(responseCode = "404", description = "Règle introuvable", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<AlertRuleResponse> findById(
            @Parameter(description = "Identifiant de la règle", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(alertRuleService.findById(id));
    }

    // -------------------------------------------------------------------------
    // PUT /api/v1/alert-rules/{id}
    // -------------------------------------------------------------------------
    @Operation(summary = "Modifier une règle d'alerte",
               description = "Met à jour tous les champs d'une règle existante.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Règle mise à jour",
                     content = @Content(schema = @Schema(implementation = AlertRuleResponse.class))),
        @ApiResponse(responseCode = "404", description = "Règle introuvable", content = @Content),
        @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<AlertRuleResponse> update(
            @Parameter(description = "Identifiant de la règle", required = true)
            @PathVariable Long id,
            @Valid @RequestBody AlertRuleRequest request) {
        return ResponseEntity.ok(alertRuleService.update(id, request));
    }

    // -------------------------------------------------------------------------
    // DELETE /api/v1/alert-rules/{id}
    // -------------------------------------------------------------------------
    @Operation(summary = "Supprimer une règle d'alerte",
               description = "Supprime la règle et toutes les alertes associées en cascade.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Règle supprimée avec succès"),
        @ApiResponse(responseCode = "404", description = "Règle introuvable", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant de la règle", required = true)
            @PathVariable Long id) {
        alertRuleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
