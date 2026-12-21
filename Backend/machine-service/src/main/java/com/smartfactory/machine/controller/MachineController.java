package com.smartfactory.machine.controller;

import com.smartfactory.machine.dto.MachineRequestDTO;
import com.smartfactory.machine.dto.MachineResponseDTO;
import com.smartfactory.machine.service.MachineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des machines
 */
@RestController
@RequestMapping("/api/machines")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Machine", description = "API de gestion des machines")
public class MachineController {

    private final MachineService machineService;

    @Operation(summary = "Créer une nouvelle machine", description = "Ajoute une nouvelle machine dans le système")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Machine créée avec succès",
            content = @Content(schema = @Schema(implementation = MachineResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "409", description = "Référence déjà existante")
    })
    @PostMapping
    public ResponseEntity<MachineResponseDTO> createMachine(@Valid @RequestBody MachineRequestDTO requestDTO) {
        log.info("POST /api/machines - Création d'une nouvelle machine");
        MachineResponseDTO response = machineService.createMachine(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Lister toutes les machines", description = "Récupère la liste complète des machines")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste des machines récupérée avec succès")
    })
    @GetMapping
    public ResponseEntity<List<MachineResponseDTO>> getAllMachines() {
        log.info("GET /api/machines - Récupération de toutes les machines");
        List<MachineResponseDTO> machines = machineService.getAllMachines();
        return ResponseEntity.ok(machines);
    }

    @Operation(summary = "Consulter une machine par ID", description = "Récupère les détails d'une machine spécifique")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Machine trouvée",
            content = @Content(schema = @Schema(implementation = MachineResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Machine introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MachineResponseDTO> getMachineById(@PathVariable Long id) {
        log.info("GET /api/machines/{} - Récupération d'une machine par ID", id);
        MachineResponseDTO machine = machineService.getMachineById(id);
        return ResponseEntity.ok(machine);
    }

    @Operation(summary = "Modifier une machine", description = "Met à jour les informations d'une machine existante")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Machine mise à jour avec succès",
            content = @Content(schema = @Schema(implementation = MachineResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Machine introuvable"),
        @ApiResponse(responseCode = "409", description = "Référence déjà existante")
    })
    @PutMapping("/{id}")
    public ResponseEntity<MachineResponseDTO> updateMachine(
            @PathVariable Long id,
            @Valid @RequestBody MachineRequestDTO requestDTO) {
        log.info("PUT /api/machines/{} - Mise à jour d'une machine", id);
        MachineResponseDTO response = machineService.updateMachine(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Supprimer une machine", description = "Supprime une machine du système")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Machine supprimée avec succès"),
        @ApiResponse(responseCode = "404", description = "Machine introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMachine(@PathVariable Long id) {
        log.info("DELETE /api/machines/{} - Suppression d'une machine", id);
        machineService.deleteMachine(id);
        return ResponseEntity.noContent().build();
    }
}
