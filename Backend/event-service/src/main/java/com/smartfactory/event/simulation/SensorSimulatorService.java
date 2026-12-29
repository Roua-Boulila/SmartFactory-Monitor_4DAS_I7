package com.smartfactory.event.simulation;

import com.smartfactory.event.dto.EventRequest;
import com.smartfactory.event.model.EventType;
import com.smartfactory.event.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * Simulation automatique de capteurs.
 *
 * <p>Génère périodiquement des mesures normales pour les machines connues.
 * Activée via {@code simulator.enabled=true} dans la configuration.</p>
 *
 * <h3>Machines simulées</h3>
 * <p>La liste des machineId est configurable via {@code simulator.machine-ids}.
 * Par défaut : machines 1, 2, 3.</p>
 *
 * <h3>Mesures normales</h3>
 * <ul>
 *   <li>TEMPERATURE : 20–75 °C</li>
 *   <li>VIBRATION : 0.1–3.0 mm/s</li>
 *   <li>PRESSURE : 1.0–4.5 bar</li>
 * </ul>
 */
@Service
@EnableScheduling
@ConditionalOnProperty(name = "simulator.enabled", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
@Slf4j
public class SensorSimulatorService {

    private final EventService eventService;
    private final Random random = new Random();

    @Value("${simulator.machine-ids:1,2,3}")
    private List<Long> machineIds;

    /**
     * Génère une mesure normale pour chaque machine simulée.
     * Intervalle configurable via {@code simulator.interval-ms} (défaut : 10 s).
     */
    @Scheduled(fixedDelayString = "${simulator.interval-ms:10000}")
    public void generateNormalMeasurements() {
        for (Long machineId : machineIds) {
            publishMeasurement(machineId, EventType.TEMPERATURE,
                    20.0 + random.nextDouble() * 55.0, "C");
        }
    }

    /**
     * Génère une mesure anormale (haute température) pour la machine donnée.
     * Utilisé par le contrôleur de simulation pour les démonstrations.
     *
     * @param machineId machine cible
     * @param type      type de mesure
     * @param value     valeur anormale (doit dépasser un seuil configuré dans alert-service)
     */
    public void triggerAbnormalMeasurement(Long machineId, EventType type, Double value) {
        log.info("SIMULATION — anomalie déclenchée : machineId={}, type={}, value={}", machineId, type, value);
        publishMeasurement(machineId, type, value, unitFor(type));
    }

    // -------------------------------------------------------------------------
    // Méthode commune : route la mesure par le même chemin que les mesures réelles
    // -------------------------------------------------------------------------
    private void publishMeasurement(Long machineId, EventType type, Double value, String unit) {
        try {
            EventRequest request = new EventRequest(machineId, type, value, unit, LocalDateTime.now());
            eventService.recordEvent(request);
            log.debug("Simulated measurement: machineId={}, type={}, value={}", machineId, type, value);
        } catch (Exception ex) {
            log.warn("Simulation skipped for machineId={}: {}", machineId, ex.getMessage());
        }
    }

    private String unitFor(EventType type) {
        return switch (type) {
            case TEMPERATURE -> "C";
            case VIBRATION   -> "mm/s";
            case PRESSURE    -> "bar";
            default          -> "";
        };
    }
}
