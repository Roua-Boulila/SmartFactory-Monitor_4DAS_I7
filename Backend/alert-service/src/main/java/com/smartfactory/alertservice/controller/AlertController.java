package com.smartfactory.alertservice.controller;

import com.smartfactory.alertservice.dto.request.AlertRequest;
import com.smartfactory.alertservice.dto.response.AlertResponse;
import com.smartfactory.alertservice.service.AlertService;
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
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts", description = "Gestion du cycle de vie des alertes")
public class AlertController {

    private final AlertService alertService;

    // -------------------------------------------------------------------------
    // POST /api/v1/alerts
    // -------------------------------------------------------------------------
    @Operation(summary = "Créer une alerte manuellement",
               description = "Crée une alerte sans passer par la détection automatique Kafka.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Alerte créée",
                     content = @Content(schema = @Schema(implementation = AlertResponse.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content),
        @ApiResponse(responseCode = "404", description = "Règle d'alerte introuvable", content = @Content)
    })
    @PostMapping
    public ResponseEntity<AlertResponse> create(
            @Valid @RequestBody AlertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alertService.create(request));
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/alerts
    // -------------------------------------------------------------------------
    @Operation(summary = "Lister toutes les alertes")
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping
    public ResponseEntity<List<AlertResponse>> findAll() {
        return ResponseEntity.ok(alertService.findAll());
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/alerts/critical
    // -------------------------------------------------------------------------
    @Operation(summary = "Lister les alertes critiques non résolues",
               description = "Retourne toutes les alertes de sévérité CRITICAL dont le statut n'est pas RESOLVED.")
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping("/critical")
    public ResponseEntity<List<AlertResponse>> findCritical() {
        return ResponseEntity.ok(alertService.findCriticalAlerts());
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/alerts/machine/{machineId}
    // -------------------------------------------------------------------------
    @Operation(summary = "Lister les alertes d'une machine",
               description = "Retourne toutes les alertes liées à l'identifiant de machine fourni.")
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping("/machine/{machineId}")
    public ResponseEntity<List<AlertResponse>> findByMachine(
            @Parameter(description = "Identifiant externe de la machine", required = true)
            @PathVariable Long machineId) {
        return ResponseEntity.ok(alertService.findByMachineId(machineId));
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/alerts/{id}
    // -------------------------------------------------------------------------
    @Operation(summary = "Obtenir une alerte par ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alerte trouvée",
                     content = @Content(schema = @Schema(implementation = AlertResponse.class))),
        @ApiResponse(responseCode = "404", description = "Alerte introuvable", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> findById(
            @Parameter(description = "Identifiant de l'alerte", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(alertService.findById(id));
    }

    // -------------------------------------------------------------------------
    // PUT /api/v1/alerts/{id}
    // -------------------------------------------------------------------------
    @Operation(summary = "Modifier une alerte",
               description = "Met à jour les champs d'une alerte existante.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alerte mise à jour",
                     content = @Content(schema = @Schema(implementation = AlertResponse.class))),
        @ApiResponse(responseCode = "404", description = "Alerte introuvable", content = @Content),
        @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<AlertResponse> update(
            @Parameter(description = "Identifiant de l'alerte", required = true)
            @PathVariable Long id,
            @Valid @RequestBody AlertRequest request) {
        return ResponseEntity.ok(alertService.update(id, request));
    }

    // -------------------------------------------------------------------------
    // DELETE /api/v1/alerts/{id}
    // -------------------------------------------------------------------------
    @Operation(summary = "Supprimer une alerte")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Alerte supprimée"),
        @ApiResponse(responseCode = "404", description = "Alerte introuvable", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant de l'alerte", required = true)
            @PathVariable Long id) {
        alertService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // PATCH /api/v1/alerts/{id}/acknowledge
    // -------------------------------------------------------------------------
    @Operation(summary = "Acquitter une alerte",
               description = "Passe le statut de l'alerte de ACTIVE à ACKNOWLEDGED.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alerte acquittée",
                     content = @Content(schema = @Schema(implementation = AlertResponse.class))),
        @ApiResponse(responseCode = "400", description = "Transition de statut invalide", content = @Content),
        @ApiResponse(responseCode = "404", description = "Alerte introuvable", content = @Content)
    })
    @PatchMapping("/{id}/acknowledge")
    public ResponseEntity<AlertResponse> acknowledge(
            @Parameter(description = "Identifiant de l'alerte", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(alertService.acknowledge(id));
    }

    // -------------------------------------------------------------------------
    // PATCH /api/v1/alerts/{id}/resolve
    // -------------------------------------------------------------------------
    @Operation(summary = "Résoudre une alerte",
               description = "Passe le statut de l'alerte à RESOLVED et enregistre resolvedAt.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alerte résolue",
                     content = @Content(schema = @Schema(implementation = AlertResponse.class))),
        @ApiResponse(responseCode = "400", description = "Transition de statut invalide", content = @Content),
        @ApiResponse(responseCode = "404", description = "Alerte introuvable", content = @Content)
    })
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<AlertResponse> resolve(
            @Parameter(description = "Identifiant de l'alerte", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(alertService.resolve(id));
    }
}
