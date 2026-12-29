package com.smartfactory.event.simulation;

import com.smartfactory.event.model.EventType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints de déclenchement manuel de la simulation.
 * Disponibles uniquement quand {@code simulator.enabled=true}.
 *
 * <p>Ces endpoints ne sont pas sécurisés (accès public) car ils sont
 * uniquement destinés aux démonstrations. En production, les sécuriser
 * avec un rôle ADMIN ou les supprimer.</p>
 */
@RestController
@RequestMapping("/api/simulator")
@ConditionalOnProperty(name = "simulator.enabled", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
@Tag(name = "Sensor Simulator", description = "Déclenchement manuel de mesures de test")
public class SensorSimulatorController {

    private final SensorSimulatorService simulatorService;

    /**
     * Déclenche une mesure anormale pour démonstration.
     *
     * <p>Exemple : {@code POST /api/simulator/trigger?machineId=1&type=TEMPERATURE&value=120.0}</p>
     */
    @PostMapping("/trigger")
    @Operation(summary = "Déclencher une mesure anormale",
               description = "Publie une mesure avec une valeur anormale pour tester le pipeline alert-service → maintenance-service")
    public ResponseEntity<String> triggerAbnormal(
            @RequestParam Long machineId,
            @RequestParam(defaultValue = "TEMPERATURE") EventType type,
            @RequestParam Double value) {

        simulatorService.triggerAbnormalMeasurement(machineId, type, value);
        return ResponseEntity.ok(
                String.format("Abnormal measurement triggered: machineId=%d, type=%s, value=%.2f",
                        machineId, type, value));
    }

    /**
     * Déclenche une mesure haute température prédéfinie (> 95 °C).
     * Destiné aux scénarios de démonstration sans paramètres.
     */
    @PostMapping("/trigger/high-temperature/{machineId}")
    @Operation(summary = "Déclencher une haute température",
               description = "Génère une mesure de 120 °C pour la machine donnée")
    public ResponseEntity<String> triggerHighTemperature(@PathVariable Long machineId) {
        simulatorService.triggerAbnormalMeasurement(machineId, EventType.TEMPERATURE, 120.0);
        return ResponseEntity.ok("High temperature triggered for machine " + machineId);
    }

    /**
     * Déclenche une vibration anormale (> seuil configuré).
     */
    @PostMapping("/trigger/high-vibration/{machineId}")
    @Operation(summary = "Déclencher une vibration anormale",
               description = "Génère une mesure de 8.5 mm/s pour la machine donnée")
    public ResponseEntity<String> triggerHighVibration(@PathVariable Long machineId) {
        simulatorService.triggerAbnormalMeasurement(machineId, EventType.VIBRATION, 8.5);
        return ResponseEntity.ok("High vibration triggered for machine " + machineId);
    }
}
