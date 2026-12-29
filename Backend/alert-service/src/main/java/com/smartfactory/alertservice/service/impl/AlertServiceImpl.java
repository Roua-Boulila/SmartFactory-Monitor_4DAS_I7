package com.smartfactory.alertservice.service.impl;

import com.smartfactory.alertservice.dto.kafka.AlertStatusEvent;
import com.smartfactory.alertservice.dto.request.AlertRequest;
import com.smartfactory.alertservice.dto.response.AlertResponse;
import com.smartfactory.alertservice.entity.Alert;
import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.enums.AlertStatus;
import com.smartfactory.alertservice.exception.InvalidStatusTransitionException;
import com.smartfactory.alertservice.exception.ResourceNotFoundException;
import com.smartfactory.alertservice.kafka.AlertStatusProducer;
import com.smartfactory.alertservice.mapper.AlertMapper;
import com.smartfactory.alertservice.repository.AlertRepository;
import com.smartfactory.alertservice.repository.AlertRuleRepository;
import com.smartfactory.alertservice.service.AlertService;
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
public class AlertServiceImpl implements AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertServiceImpl.class);

    private final AlertRepository alertRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final AlertMapper alertMapper;
    private final AlertStatusProducer alertStatusProducer;

    @Override
    public AlertResponse create(AlertRequest request) {
        log.info("Création manuelle d'une alerte pour machineId={}", request.getMachineId());
        AlertRule rule = getRuleOrThrow(request.getAlertRuleId());

        Alert alert = Alert.builder()
                .eventId(request.getEventId())
                .machineId(request.getMachineId())
                .metricType(request.getMetricType())
                .measuredValue(request.getMeasuredValue())
                .thresholdValue(request.getThresholdValue())
                .severity(request.getSeverity())
                .message(request.getMessage())
                .status(request.getStatus() != null ? request.getStatus() : AlertStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .alertRule(rule)
                .build();

        Alert saved = alertRepository.save(alert);
        log.info("Alerte créée id={}", saved.getId());
        return alertMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertResponse> findAll() {
        return alertMapper.toResponseList(alertRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public AlertResponse findById(Long id) {
        return alertMapper.toResponse(getOrThrow(id));
    }

    @Override
    public AlertResponse update(Long id, AlertRequest request) {
        log.info("Mise à jour de l'alerte id={}", id);
        Alert existing = getOrThrow(id);

        existing.setMachineId(request.getMachineId());
        existing.setMetricType(request.getMetricType());
        existing.setMeasuredValue(request.getMeasuredValue());
        existing.setThresholdValue(request.getThresholdValue());
        existing.setSeverity(request.getSeverity());
        existing.setMessage(request.getMessage());

        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        if (request.getAlertRuleId() != null) {
            existing.setAlertRule(getRuleOrThrow(request.getAlertRuleId()));
        }

        return alertMapper.toResponse(alertRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        log.info("Suppression de l'alerte id={}", id);
        Alert alert = getOrThrow(id);
        alertRepository.delete(alert);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertResponse> findCriticalAlerts() {
        return alertMapper.toResponseList(alertRepository.findCriticalAlerts());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertResponse> findByMachineId(Long machineId) {
        return alertMapper.toResponseList(alertRepository.findByMachineId(machineId));
    }

    @Override
    public AlertResponse acknowledge(Long id) {
        Alert alert = getOrThrow(id);
        AlertStatus previous = alert.getStatus();
        validateTransition(alert, AlertStatus.ACKNOWLEDGED);
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        Alert saved = alertRepository.save(alert);
        log.info("Alerte id={} acquittée", id);

        try {
            alertStatusProducer.publishStatusChange(AlertStatusEvent.builder()
                    .alertId(saved.getId())
                    .machineId(saved.getMachineId())
                    .metricType(saved.getMetricType())
                    .measuredValue(saved.getMeasuredValue())
                    .severity(saved.getSeverity())
                    .previousStatus(previous)
                    .newStatus(AlertStatus.ACKNOWLEDGED)
                    .changedAt(LocalDateTime.now())
                    .eventType("ACKNOWLEDGED")
                    .build());
        } catch (Exception e) {
            log.error("Failed to publish alert status event for alertId={}: {}", id, e.getMessage(), e);
        }

        return alertMapper.toResponse(saved);
    }

    @Override
    public AlertResponse resolve(Long id) {
        Alert alert = getOrThrow(id);
        AlertStatus previous = alert.getStatus();
        validateTransition(alert, AlertStatus.RESOLVED);
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());
        Alert saved = alertRepository.save(alert);
        log.info("Alerte id={} résolue", id);

        try {
            alertStatusProducer.publishStatusChange(AlertStatusEvent.builder()
                    .alertId(saved.getId())
                    .machineId(saved.getMachineId())
                    .metricType(saved.getMetricType())
                    .measuredValue(saved.getMeasuredValue())
                    .severity(saved.getSeverity())
                    .previousStatus(previous)
                    .newStatus(AlertStatus.RESOLVED)
                    .changedAt(saved.getResolvedAt())
                    .eventType("RESOLVED")
                    .build());
        } catch (Exception e) {
            log.error("Failed to publish alert status event for alertId={}: {}", id, e.getMessage(), e);
        }

        return alertMapper.toResponse(saved);
    }

    private Alert getOrThrow(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert", id));
    }

    private AlertRule getRuleOrThrow(Long ruleId) {
        return alertRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("AlertRule", ruleId));
    }

    private void validateTransition(Alert alert, AlertStatus target) {
        if (AlertStatus.RESOLVED.equals(alert.getStatus())) {
            throw new InvalidStatusTransitionException(alert.getStatus(), target);
        }
        if (AlertStatus.ACKNOWLEDGED.equals(alert.getStatus())
                && AlertStatus.ACKNOWLEDGED.equals(target)) {
            throw new InvalidStatusTransitionException(alert.getStatus(), target);
        }
    }
}
