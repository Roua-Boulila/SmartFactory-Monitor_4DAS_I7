package com.smartfactory.alertservice.repository;

import com.smartfactory.alertservice.entity.Alert;
import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.enums.AlertStatus;
import com.smartfactory.alertservice.enums.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    /** Alertes filtrées par statut. */
    List<Alert> findByStatus(AlertStatus status);

    /** Alertes filtrées par sévérité. */
    List<Alert> findBySeverity(Severity severity);

    /** Alertes liées à une machine donnée (identifiant externe). */
    List<Alert> findByMachineId(Long machineId);

    /** Alertes générées par une règle donnée. */
    List<Alert> findByAlertRule(AlertRule alertRule);

    /** Alertes critiques actives ou non résolues. */
    @Query("SELECT a FROM Alert a WHERE a.severity = 'CRITICAL' AND a.status <> 'RESOLVED'")
    List<Alert> findCriticalAlerts();

    /**
     * Recherche une alerte déjà existante pour un eventId donné.
     * Utilisé pour garantir l'idempotence du traitement Kafka.
     */
    Optional<Alert> findByEventId(Long eventId);

    /** Alertes d'une machine avec un statut donné. */
    List<Alert> findByMachineIdAndStatus(Long machineId, AlertStatus status);

    /** Alertes générées par une règle pour un eventId. */
    boolean existsByEventIdAndAlertRule(Long eventId, AlertRule alertRule);
}
