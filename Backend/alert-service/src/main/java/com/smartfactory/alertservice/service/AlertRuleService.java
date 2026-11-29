package com.smartfactory.alertservice.service;

import com.smartfactory.alertservice.dto.request.AlertRuleRequest;
import com.smartfactory.alertservice.dto.response.AlertRuleResponse;

import java.util.List;

/**
 * Contrat du service de gestion des règles d'alerte.
 */
public interface AlertRuleService {

    AlertRuleResponse create(AlertRuleRequest request);

    List<AlertRuleResponse> findAll();

    AlertRuleResponse findById(Long id);

    AlertRuleResponse update(Long id, AlertRuleRequest request);

    void delete(Long id);

    List<AlertRuleResponse> findEnabledRules();
}
