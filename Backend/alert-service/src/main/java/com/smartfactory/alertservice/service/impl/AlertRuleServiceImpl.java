package com.smartfactory.alertservice.service.impl;

import com.smartfactory.alertservice.dto.request.AlertRuleRequest;
import com.smartfactory.alertservice.dto.response.AlertRuleResponse;
import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.exception.ResourceNotFoundException;
import com.smartfactory.alertservice.mapper.AlertRuleMapper;
import com.smartfactory.alertservice.repository.AlertRuleRepository;
import com.smartfactory.alertservice.service.AlertRuleService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AlertRuleServiceImpl implements AlertRuleService {

    private static final Logger log = LoggerFactory.getLogger(AlertRuleServiceImpl.class);

    private final AlertRuleRepository alertRuleRepository;
    private final AlertRuleMapper alertRuleMapper;

    @Override
    public AlertRuleResponse create(AlertRuleRequest request) {
        log.info("Création d'une règle d'alerte : {}", request.getName());
        AlertRule rule = alertRuleMapper.toEntity(request);
        AlertRule saved = alertRuleRepository.save(rule);
        log.info("Règle créée avec l'id : {}", saved.getId());
        return alertRuleMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertRuleResponse> findAll() {
        return alertRuleMapper.toResponseList(alertRuleRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public AlertRuleResponse findById(Long id) {
        AlertRule rule = getOrThrow(id);
        return alertRuleMapper.toResponse(rule);
    }

    @Override
    public AlertRuleResponse update(Long id, AlertRuleRequest request) {
        log.info("Mise à jour de la règle id={}", id);
        AlertRule existing = getOrThrow(id);
        alertRuleMapper.updateEntityFromRequest(request, existing);
        AlertRule updated = alertRuleRepository.save(existing);
        return alertRuleMapper.toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        log.info("Suppression de la règle id={}", id);
        AlertRule rule = getOrThrow(id);
        alertRuleRepository.delete(rule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertRuleResponse> findEnabledRules() {
        return alertRuleMapper.toResponseList(alertRuleRepository.findByEnabledTrue());
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------
    private AlertRule getOrThrow(Long id) {
        return alertRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AlertRule", id));
    }
}
