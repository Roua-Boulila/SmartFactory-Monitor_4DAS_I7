package com.smartfactory.alertservice.service;

import com.smartfactory.alertservice.dto.kafka.TelemetryEvent;
import com.smartfactory.alertservice.entity.Alert;
import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.enums.ComparisonOperator;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import com.smartfactory.alertservice.kafka.AlertProducer;
import com.smartfactory.alertservice.repository.AlertRepository;
import com.smartfactory.alertservice.repository.AlertRuleRepository;
import com.smartfactory.alertservice.service.impl.AnomalyDetectionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AnomalyDetectionService – tests unitaires")
class AnomalyDetectionServiceTest {

    @Mock private AlertRuleRepository alertRuleRepository;
    @Mock private AlertRepository alertRepository;
    @Mock private AlertProducer alertProducer;

    @InjectMocks
    private AnomalyDetectionServiceImpl anomalyDetectionService;

    private AlertRule criticalRule;

    @BeforeEach
    void setUp() {
        criticalRule = AlertRule.builder()
                .id(1L)
                .name("Température critique moteur")
                .metricType(MetricType.TEMPERATURE)
                .operator(ComparisonOperator.GREATER_THAN)
                .threshold(80.0)
                .severity(Severity.CRITICAL)
                .enabled(true)
                .build();
    }

    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Dépassement de seuil GREATER_THAN → alerte créée et publiée")
    void processEvent_shouldCreateAlert_whenThresholdExceeded() {
        TelemetryEvent event = new TelemetryEvent(101L, 5L, MetricType.TEMPERATURE, 95.5, LocalDateTime.now());

        when(alertRuleRepository.findByMetricTypeAndEnabledTrue(MetricType.TEMPERATURE))
                .thenReturn(List.of(criticalRule));
        when(alertRepository.existsByEventIdAndAlertRule(101L, criticalRule)).thenReturn(false);

        ArgumentCaptor<Alert> alertCaptor = ArgumentCaptor.forClass(Alert.class);
        when(alertRepository.save(alertCaptor.capture())).thenAnswer(inv -> {
            Alert a = inv.getArgument(0);
            // simulate generated ID
            return Alert.builder()
                    .id(1L).eventId(a.getEventId()).machineId(a.getMachineId())
                    .metricType(a.getMetricType()).measuredValue(a.getMeasuredValue())
                    .thresholdValue(a.getThresholdValue()).severity(a.getSeverity())
                    .message(a.getMessage()).status(a.getStatus())
                    .createdAt(a.getCreatedAt()).alertRule(a.getAlertRule())
                    .build();
        });

        anomalyDetectionService.processEvent(event);

        // L'alerte a été sauvegardée
        Alert saved = alertCaptor.getValue();
        assertThat(saved.getMeasuredValue()).isEqualTo(95.5);
        assertThat(saved.getSeverity()).isEqualTo(Severity.CRITICAL);

        // Le producteur Kafka a été appelé
        verify(alertProducer, times(1)).publishAlertCreated(any());
    }

    @Test
    @DisplayName("Valeur en dessous du seuil GREATER_THAN → aucune alerte créée")
    void processEvent_shouldNotCreateAlert_whenBelowThreshold() {
        TelemetryEvent event = new TelemetryEvent(102L, 5L, MetricType.TEMPERATURE, 70.0, LocalDateTime.now());

        when(alertRuleRepository.findByMetricTypeAndEnabledTrue(MetricType.TEMPERATURE))
                .thenReturn(List.of(criticalRule));

        anomalyDetectionService.processEvent(event);

        verify(alertRepository, never()).save(any());
        verify(alertProducer, never()).publishAlertCreated(any());
    }

    @Test
    @DisplayName("Idempotence : événement déjà traité → aucune alerte recréée")
    void processEvent_shouldBeIdempotent_whenEventAlreadyProcessed() {
        TelemetryEvent event = new TelemetryEvent(101L, 5L, MetricType.TEMPERATURE, 95.5, LocalDateTime.now());

        when(alertRuleRepository.findByMetricTypeAndEnabledTrue(MetricType.TEMPERATURE))
                .thenReturn(List.of(criticalRule));
        // Alerte déjà existante pour ce couple (eventId, règle)
        when(alertRepository.existsByEventIdAndAlertRule(101L, criticalRule)).thenReturn(true);

        anomalyDetectionService.processEvent(event);

        verify(alertRepository, never()).save(any());
        verify(alertProducer, never()).publishAlertCreated(any());
    }

    @Test
    @DisplayName("Aucune règle active pour ce type de métrique → rien ne se passe")
    void processEvent_shouldDoNothing_whenNoRulesFound() {
        TelemetryEvent event = new TelemetryEvent(103L, 5L, MetricType.PRESSURE, 10.0, LocalDateTime.now());

        when(alertRuleRepository.findByMetricTypeAndEnabledTrue(MetricType.PRESSURE))
                .thenReturn(List.of());

        anomalyDetectionService.processEvent(event);

        verify(alertRepository, never()).save(any());
    }

    @Test
    @DisplayName("Opérateur LESS_THAN – valeur inférieure au seuil → alerte créée")
    void processEvent_shouldCreateAlert_withLessThanOperator() {
        AlertRule pressureRule = AlertRule.builder()
                .id(2L).name("Pression trop basse").metricType(MetricType.PRESSURE)
                .operator(ComparisonOperator.LESS_THAN).threshold(5.0)
                .severity(Severity.HIGH).enabled(true).build();

        TelemetryEvent event = new TelemetryEvent(104L, 3L, MetricType.PRESSURE, 2.0, LocalDateTime.now());

        when(alertRuleRepository.findByMetricTypeAndEnabledTrue(MetricType.PRESSURE))
                .thenReturn(List.of(pressureRule));
        when(alertRepository.existsByEventIdAndAlertRule(104L, pressureRule)).thenReturn(false);
        when(alertRepository.save(any())).thenAnswer(inv -> {
            Alert a = inv.getArgument(0);
            return Alert.builder().id(2L).eventId(a.getEventId()).machineId(a.getMachineId())
                    .metricType(a.getMetricType()).measuredValue(a.getMeasuredValue())
                    .thresholdValue(a.getThresholdValue()).severity(a.getSeverity())
                    .message(a.getMessage()).status(a.getStatus())
                    .createdAt(a.getCreatedAt()).alertRule(a.getAlertRule()).build();
        });

        anomalyDetectionService.processEvent(event);

        verify(alertRepository, times(1)).save(any());
        verify(alertProducer, times(1)).publishAlertCreated(any());
    }

    @Test
    @DisplayName("Opérateur EQUAL – valeur égale au seuil → alerte créée")
    void processEvent_shouldCreateAlert_withEqualOperator() {
        AlertRule equalRule = AlertRule.builder()
                .id(3L).name("Status machine OFF").metricType(MetricType.MACHINE_STATUS)
                .operator(ComparisonOperator.EQUAL).threshold(0.0)
                .severity(Severity.MEDIUM).enabled(true).build();

        TelemetryEvent event = new TelemetryEvent(105L, 7L, MetricType.MACHINE_STATUS, 0.0, LocalDateTime.now());

        when(alertRuleRepository.findByMetricTypeAndEnabledTrue(MetricType.MACHINE_STATUS))
                .thenReturn(List.of(equalRule));
        when(alertRepository.existsByEventIdAndAlertRule(105L, equalRule)).thenReturn(false);
        when(alertRepository.save(any())).thenAnswer(inv -> {
            Alert a = inv.getArgument(0);
            return Alert.builder().id(3L).eventId(a.getEventId()).machineId(a.getMachineId())
                    .metricType(a.getMetricType()).measuredValue(a.getMeasuredValue())
                    .thresholdValue(a.getThresholdValue()).severity(a.getSeverity())
                    .message(a.getMessage()).status(a.getStatus())
                    .createdAt(a.getCreatedAt()).alertRule(a.getAlertRule()).build();
        });

        anomalyDetectionService.processEvent(event);

        verify(alertRepository, times(1)).save(any());
    }
}
