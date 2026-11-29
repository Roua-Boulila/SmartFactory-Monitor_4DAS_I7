package com.smartfactory.alertservice.service.impl;

import com.smartfactory.alertservice.dto.kafka.AlertCreatedEvent;
import com.smartfactory.alertservice.dto.kafka.TelemetryEvent;
import com.smartfactory.alertservice.entity.Alert;
import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.enums.AlertStatus;
import com.smartfactory.alertservice.kafka.AlertProducer;
import com.smartfactory.alertservice.repository.AlertRepository;
import com.smartfactory.alertservice.repository.AlertRuleRepository;
import com.smartfactory.alertservice.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AnomalyDetectionServiceImpl implements AnomalyDetectionService {

    private static final Logger log = LoggerFactory.getLogger(AnomalyDetectionServiceImpl.class);

    private final AlertRuleRepository alertRuleRepository;
    private final AlertRepository alertRepository;
    private final AlertProducer alertProducer;

    @Override
    public void processEvent(TelemetryEvent event) {
        log.debug("Traitement de l'événement : eventId={}, machineId={}, metricType={}, value={}",
                event.getEventId(), event.getMachineId(), event.getMetricType(), event.getValue());

        // Récupère toutes les règles actives pour ce type de métrique
        List<AlertRule> rules = alertRuleRepository
                .findByMetricTypeAndEnabledTrue(event.getMetricType());

        if (rules.isEmpty()) {
            log.debug("Aucune règle active pour le type {}", event.getMetricType());
            return;
        }

        for (AlertRule rule : rules) {
            processRule(event, rule);
        }
    }

    // -------------------------------------------------------------------------
    // Évaluation d'une règle
    // -------------------------------------------------------------------------

    private void processRule(TelemetryEvent event, AlertRule rule) {
        if (!conditionTriggered(event.getValue(), rule)) {
            log.debug("Règle id={} non déclenchée (valeur={}, seuil={}, op={})",
                    rule.getId(), event.getValue(), rule.getThreshold(), rule.getOperator());
            return;
        }

        // Idempotence : vérifie si une alerte existe déjà pour ce couple (eventId, règle)
        if (event.getEventId() != null
                && alertRepository.existsByEventIdAndAlertRule(event.getEventId(), rule)) {
            log.info("Alerte déjà existante pour eventId={} et ruleId={}. Traitement ignoré.",
                    event.getEventId(), rule.getId());
            return;
        }

        Alert alert = buildAlert(event, rule);
        Alert saved = alertRepository.save(alert);
        log.info("Alerte créée : id={}, severity={}, machineId={}, metricType={}",
                saved.getId(), saved.getSeverity(), saved.getMachineId(), saved.getMetricType());

        // Publication sur Kafka
        AlertCreatedEvent kafkaEvent = toKafkaEvent(saved, rule);
        alertProducer.publishAlertCreated(kafkaEvent);
    }

    // -------------------------------------------------------------------------
    // Évaluation de la condition
    // -------------------------------------------------------------------------

    private boolean conditionTriggered(Double measuredValue, AlertRule rule) {
        if (measuredValue == null || rule.getThreshold() == null) {
            return false;
        }
        switch (rule.getOperator()) {
            case GREATER_THAN: return measuredValue > rule.getThreshold();
            case LESS_THAN:    return measuredValue < rule.getThreshold();
            case EQUAL:        return Double.compare(measuredValue, rule.getThreshold()) == 0;
            default:           return false;
        }
    }

    // -------------------------------------------------------------------------
    // Construction de l'alerte
    // -------------------------------------------------------------------------

    private Alert buildAlert(TelemetryEvent event, AlertRule rule) {
        String msg = String.format(
                "[%s] Machine %d : valeur %.2f %s seuil %.2f → %s",
                event.getMetricType(),
                event.getMachineId(),
                event.getValue(),
                operatorLabel(rule),
                rule.getThreshold(),
                rule.getSeverity());

        return Alert.builder()
                .eventId(event.getEventId())
                .machineId(event.getMachineId())
                .metricType(event.getMetricType())
                .measuredValue(event.getValue())
                .thresholdValue(rule.getThreshold())
                .severity(rule.getSeverity())
                .message(msg)
                .status(AlertStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .alertRule(rule)
                .build();
    }

    private String operatorLabel(AlertRule rule) {
        switch (rule.getOperator()) {
            case GREATER_THAN: return ">";
            case LESS_THAN:    return "<";
            case EQUAL:        return "=";
            default:           return "?";
        }
    }

    // -------------------------------------------------------------------------
    // Conversion vers l'événement Kafka sortant
    // -------------------------------------------------------------------------

    private AlertCreatedEvent toKafkaEvent(Alert alert, AlertRule rule) {
        return AlertCreatedEvent.builder()
                .alertId(alert.getId())
                .eventId(alert.getEventId())
                .machineId(alert.getMachineId())
                .metricType(alert.getMetricType())
                .measuredValue(alert.getMeasuredValue())
                .thresholdValue(alert.getThresholdValue())
                .severity(alert.getSeverity())
                .status(alert.getStatus())
                .message(alert.getMessage())
                .createdAt(alert.getCreatedAt())
                .alertRuleId(rule.getId())
                .alertRuleName(rule.getName())
                .build();
    }
}
