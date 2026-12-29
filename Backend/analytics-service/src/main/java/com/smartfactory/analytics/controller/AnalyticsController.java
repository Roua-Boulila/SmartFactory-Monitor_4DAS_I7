package com.smartfactory.analytics.controller;

import com.smartfactory.analytics.dto.response.*;
import com.smartfactory.analytics.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST pour les statistiques et analytiques de SmartFactory Monitor.
 * 
 * Expose des endpoints pour consulter :
 * - Le dashboard global avec toutes les statistiques
 * - Les statistiques par domaine (machines, événements, alertes, pièces)
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Analytics", description = "API de statistiques et d'analyse")
public class AnalyticsController {

    private final DashboardService dashboardService;
    private final MachineStatsService machineStatsService;
    private final EventStatsService eventStatsService;
    private final AlertStatsService alertStatsService;
    private final SparePartStatsService sparePartStatsService;

    // =========================================================================
    // DASHBOARD GLOBAL
    // =========================================================================

    @Operation(
            summary = "Dashboard global",
            description = "Récupère toutes les statistiques agrégées pour le dashboard principal"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Dashboard généré avec succès",
                    content = @Content(schema = @Schema(implementation = DashboardResponse.class))
            )
    })
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard() {
        log.info("GET /api/analytics/dashboard - Récupération du dashboard global");
        DashboardResponse dashboard = dashboardService.getDashboard();
        return ResponseEntity.ok(dashboard);
    }

    // =========================================================================
    // STATISTIQUES MACHINES
    // =========================================================================

    @Operation(
            summary = "Statistiques des machines",
            description = "Récupère les statistiques globales des machines (total, répartition par statut)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistiques des machines récupérées",
                    content = @Content(schema = @Schema(implementation = MachineStatsResponse.class))
            )
    })
    @GetMapping("/machines")
    public ResponseEntity<MachineStatsResponse> getMachineStats() {
        log.info("GET /api/analytics/machines - Récupération des statistiques machines");
        MachineStatsResponse stats = machineStatsService.getGlobalStats();
        return ResponseEntity.ok(stats);
    }

    // =========================================================================
    // STATISTIQUES ÉVÉNEMENTS
    // =========================================================================

    @Operation(
            summary = "Statistiques des événements",
            description = "Récupère les statistiques des événements de télémétrie (total, par type, par machine)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistiques des événements récupérées",
                    content = @Content(schema = @Schema(implementation = EventStatsResponse.class))
            )
    })
    @GetMapping("/events")
    public ResponseEntity<EventStatsResponse> getEventStats() {
        log.info("GET /api/analytics/events - Récupération des statistiques événements");
        EventStatsResponse stats = eventStatsService.getGlobalStats();
        return ResponseEntity.ok(stats);
    }

    // =========================================================================
    // STATISTIQUES ALERTES
    // =========================================================================

    @Operation(
            summary = "Statistiques des alertes",
            description = "Récupère les statistiques des alertes (total, par sévérité, par statut, par machine)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistiques des alertes récupérées",
                    content = @Content(schema = @Schema(implementation = AlertStatsResponse.class))
            )
    })
    @GetMapping("/alerts")
    public ResponseEntity<AlertStatsResponse> getAlertStats() {
        log.info("GET /api/analytics/alerts - Récupération des statistiques alertes");
        AlertStatsResponse stats = alertStatsService.getGlobalStats();
        return ResponseEntity.ok(stats);
    }

    // =========================================================================
    // STATISTIQUES PIÈCES DE RECHANGE
    // =========================================================================

    @Operation(
            summary = "Statistiques des pièces de rechange",
            description = "Récupère les statistiques des pièces de rechange (total, stock faible, ruptures, mouvements, réservations)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistiques des pièces récupérées",
                    content = @Content(schema = @Schema(implementation = SparePartStatsResponse.class))
            )
    })
    @GetMapping("/spare-parts")
    public ResponseEntity<SparePartStatsResponse> getSparePartStats() {
        log.info("GET /api/analytics/spare-parts - Récupération des statistiques pièces de rechange");
        SparePartStatsResponse stats = sparePartStatsService.getGlobalStats();
        return ResponseEntity.ok(stats);
    }
}
