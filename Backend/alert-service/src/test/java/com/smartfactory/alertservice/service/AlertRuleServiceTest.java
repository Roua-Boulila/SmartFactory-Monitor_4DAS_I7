package com.smartfactory.alertservice.service;

import com.smartfactory.alertservice.dto.request.AlertRuleRequest;
import com.smartfactory.alertservice.dto.response.AlertRuleResponse;
import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.enums.ComparisonOperator;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import com.smartfactory.alertservice.exception.ResourceNotFoundException;
import com.smartfactory.alertservice.mapper.AlertRuleMapper;
import com.smartfactory.alertservice.repository.AlertRuleRepository;
import com.smartfactory.alertservice.service.impl.AlertRuleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AlertRuleService – tests unitaires")
class AlertRuleServiceTest {

    @Mock
    private AlertRuleRepository alertRuleRepository;

    @Mock
    private AlertRuleMapper alertRuleMapper;

    @InjectMocks
    private AlertRuleServiceImpl alertRuleService;

    private AlertRuleRequest request;
    private AlertRule rule;
    private AlertRuleResponse response;

    @BeforeEach
    void setUp() {
        request = new AlertRuleRequest();
        request.setName("Température critique");
        request.setMetricType(MetricType.TEMPERATURE);
        request.setOperator(ComparisonOperator.GREATER_THAN);
        request.setThreshold(80.0);
        request.setSeverity(Severity.CRITICAL);
        request.setEnabled(true);

        rule = AlertRule.builder()
                .id(1L)
                .name("Température critique")
                .metricType(MetricType.TEMPERATURE)
                .operator(ComparisonOperator.GREATER_THAN)
                .threshold(80.0)
                .severity(Severity.CRITICAL)
                .enabled(true)
                .build();

        response = new AlertRuleResponse();
        response.setId(1L);
        response.setName("Température critique");
        response.setMetricType(MetricType.TEMPERATURE);
        response.setOperator(ComparisonOperator.GREATER_THAN);
        response.setThreshold(80.0);
        response.setSeverity(Severity.CRITICAL);
        response.setEnabled(true);
    }

    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Création d'une règle – succès")
    void create_shouldReturnCreatedRule() {
        when(alertRuleMapper.toEntity(request)).thenReturn(rule);
        when(alertRuleRepository.save(rule)).thenReturn(rule);
        when(alertRuleMapper.toResponse(rule)).thenReturn(response);

        AlertRuleResponse result = alertRuleService.create(request);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Température critique");
        verify(alertRuleRepository, times(1)).save(rule);
    }

    @Test
    @DisplayName("Récupération par ID – règle existante")
    void findById_shouldReturnRule_whenExists() {
        when(alertRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(alertRuleMapper.toResponse(rule)).thenReturn(response);

        AlertRuleResponse result = alertRuleService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Récupération par ID – règle inexistante → ResourceNotFoundException")
    void findById_shouldThrow_whenNotFound() {
        when(alertRuleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertRuleService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Mise à jour d'une règle – succès")
    void update_shouldUpdateRule() {
        when(alertRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        doNothing().when(alertRuleMapper).updateEntityFromRequest(request, rule);
        when(alertRuleRepository.save(rule)).thenReturn(rule);
        when(alertRuleMapper.toResponse(rule)).thenReturn(response);

        AlertRuleResponse result = alertRuleService.update(1L, request);

        assertThat(result).isNotNull();
        verify(alertRuleMapper).updateEntityFromRequest(request, rule);
        verify(alertRuleRepository).save(rule);
    }

    @Test
    @DisplayName("Suppression d'une règle – succès")
    void delete_shouldDeleteRule_whenExists() {
        when(alertRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        doNothing().when(alertRuleRepository).delete(rule);

        assertThatCode(() -> alertRuleService.delete(1L)).doesNotThrowAnyException();
        verify(alertRuleRepository).delete(rule);
    }

    @Test
    @DisplayName("Suppression – règle inexistante → ResourceNotFoundException")
    void delete_shouldThrow_whenNotFound() {
        when(alertRuleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertRuleService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Lister les règles activées")
    void findEnabledRules_shouldReturnEnabledRules() {
        when(alertRuleRepository.findByEnabledTrue()).thenReturn(List.of(rule));
        when(alertRuleMapper.toResponseList(List.of(rule))).thenReturn(List.of(response));

        List<AlertRuleResponse> result = alertRuleService.findEnabledRules();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEnabled()).isTrue();
    }
}
