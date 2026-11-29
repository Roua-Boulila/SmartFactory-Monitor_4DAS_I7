package com.smartfactory.alertservice.service;

import com.smartfactory.alertservice.dto.request.AlertRequest;
import com.smartfactory.alertservice.dto.response.AlertResponse;
import com.smartfactory.alertservice.entity.Alert;
import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.enums.*;
import com.smartfactory.alertservice.exception.InvalidStatusTransitionException;
import com.smartfactory.alertservice.exception.ResourceNotFoundException;
import com.smartfactory.alertservice.mapper.AlertMapper;
import com.smartfactory.alertservice.repository.AlertRepository;
import com.smartfactory.alertservice.repository.AlertRuleRepository;
import com.smartfactory.alertservice.service.impl.AlertServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AlertService – tests unitaires")
class AlertServiceTest {

    @Mock private AlertRepository alertRepository;
    @Mock private AlertRuleRepository alertRuleRepository;
    @Mock private AlertMapper alertMapper;

    @InjectMocks
    private AlertServiceImpl alertService;

    private AlertRule rule;
    private Alert alert;
    private AlertResponse alertResponse;
    private AlertRequest alertRequest;

    @BeforeEach
    void setUp() {
        rule = AlertRule.builder()
                .id(1L).name("Règle temp")
                .metricType(MetricType.TEMPERATURE)
                .operator(ComparisonOperator.GREATER_THAN)
                .threshold(80.0).severity(Severity.CRITICAL).enabled(true)
                .build();

        alert = Alert.builder()
                .id(1L).eventId(101L).machineId(5L)
                .metricType(MetricType.TEMPERATURE)
                .measuredValue(95.5).thresholdValue(80.0)
                .severity(Severity.CRITICAL).message("Alerte critique")
                .status(AlertStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .alertRule(rule)
                .build();

        alertResponse = new AlertResponse();
        alertResponse.setId(1L);
        alertResponse.setMachineId(5L);
        alertResponse.setStatus(AlertStatus.ACTIVE);
        alertResponse.setSeverity(Severity.CRITICAL);

        alertRequest = new AlertRequest();
        alertRequest.setEventId(101L);
        alertRequest.setMachineId(5L);
        alertRequest.setMetricType(MetricType.TEMPERATURE);
        alertRequest.setMeasuredValue(95.5);
        alertRequest.setThresholdValue(80.0);
        alertRequest.setSeverity(Severity.CRITICAL);
        alertRequest.setMessage("Alerte critique");
        alertRequest.setStatus(AlertStatus.ACTIVE);
        alertRequest.setAlertRuleId(1L);
    }

    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Création d'une alerte – succès")
    void create_shouldReturnCreatedAlert() {
        when(alertRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(alertRepository.save(any(Alert.class))).thenReturn(alert);
        when(alertMapper.toResponse(alert)).thenReturn(alertResponse);

        AlertResponse result = alertService.create(alertRequest);

        assertThat(result).isNotNull();
        assertThat(result.getMachineId()).isEqualTo(5L);
        verify(alertRepository).save(any(Alert.class));
    }

    @Test
    @DisplayName("Consultation de toutes les alertes")
    void findAll_shouldReturnAllAlerts() {
        when(alertRepository.findAll()).thenReturn(List.of(alert));
        when(alertMapper.toResponseList(List.of(alert))).thenReturn(List.of(alertResponse));

        List<AlertResponse> result = alertService.findAll();

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Recherche des alertes critiques")
    void findCriticalAlerts_shouldReturnCritical() {
        when(alertRepository.findCriticalAlerts()).thenReturn(List.of(alert));
        when(alertMapper.toResponseList(List.of(alert))).thenReturn(List.of(alertResponse));

        List<AlertResponse> result = alertService.findCriticalAlerts();

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getSeverity()).isEqualTo(Severity.CRITICAL);
    }

    @Test
    @DisplayName("Acquittement d'une alerte ACTIVE → ACKNOWLEDGED")
    void acknowledge_shouldChangeStatusToAcknowledged() {
        when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));
        when(alertRepository.save(alert)).thenReturn(alert);

        AlertResponse expected = new AlertResponse();
        expected.setId(1L);
        expected.setStatus(AlertStatus.ACKNOWLEDGED);
        when(alertMapper.toResponse(alert)).thenReturn(expected);

        AlertResponse result = alertService.acknowledge(1L);

        verify(alertRepository).save(alert);
        assertThat(alert.getStatus()).isEqualTo(AlertStatus.ACKNOWLEDGED);
    }

    @Test
    @DisplayName("Résolution d'une alerte → RESOLVED avec resolvedAt renseigné")
    void resolve_shouldChangeStatusAndSetResolvedAt() {
        when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));
        when(alertRepository.save(alert)).thenReturn(alert);

        AlertResponse expected = new AlertResponse();
        expected.setId(1L);
        expected.setStatus(AlertStatus.RESOLVED);
        when(alertMapper.toResponse(alert)).thenReturn(expected);

        alertService.resolve(1L);

        assertThat(alert.getStatus()).isEqualTo(AlertStatus.RESOLVED);
        assertThat(alert.getResolvedAt()).isNotNull();
    }

    @Test
    @DisplayName("Acquittement d'une alerte déjà RESOLVED → InvalidStatusTransitionException")
    void acknowledge_shouldThrow_whenAlreadyResolved() {
        alert.setStatus(AlertStatus.RESOLVED);
        when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));

        assertThatThrownBy(() -> alertService.acknowledge(1L))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    @DisplayName("Résolution d'une alerte déjà RESOLVED → InvalidStatusTransitionException")
    void resolve_shouldThrow_whenAlreadyResolved() {
        alert.setStatus(AlertStatus.RESOLVED);
        when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));

        assertThatThrownBy(() -> alertService.resolve(1L))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    @DisplayName("findById – alerte inexistante → ResourceNotFoundException")
    void findById_shouldThrow_whenNotFound() {
        when(alertRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findByMachineId – retourne les alertes de la machine")
    void findByMachineId_shouldReturnAlertsForMachine() {
        when(alertRepository.findByMachineId(5L)).thenReturn(List.of(alert));
        when(alertMapper.toResponseList(List.of(alert))).thenReturn(List.of(alertResponse));

        List<AlertResponse> result = alertService.findByMachineId(5L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMachineId()).isEqualTo(5L);
    }
}
