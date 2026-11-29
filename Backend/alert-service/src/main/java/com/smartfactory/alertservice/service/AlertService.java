package com.smartfactory.alertservice.service;

import com.smartfactory.alertservice.dto.request.AlertRequest;
import com.smartfactory.alertservice.dto.response.AlertResponse;

import java.util.List;

/**
 * Contrat du service de gestion des alertes.
 */
public interface AlertService {

    AlertResponse create(AlertRequest request);

    List<AlertResponse> findAll();

    AlertResponse findById(Long id);

    AlertResponse update(Long id, AlertRequest request);

    void delete(Long id);

    List<AlertResponse> findCriticalAlerts();

    List<AlertResponse> findByMachineId(Long machineId);

    AlertResponse acknowledge(Long id);

    AlertResponse resolve(Long id);
}
