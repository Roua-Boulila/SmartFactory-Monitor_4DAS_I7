package com.smartfactory.event.client;

/**
 * Appel a machine-service pour verifier qu'une machine existe.
 * Point d'integration : l'implementation reelle (OpenFeign, GET /api/machines/{id})
 * est ajoutee par l'equipe machine-service. Tant qu'elle n'existe pas,
 * EventService fonctionne sans verification.
 */
public interface MachineServiceClient {

    /**
     * @throws com.smartfactory.event.exception.MachineNotFoundException            machine inconnue (404)
     * @throws com.smartfactory.event.exception.MachineServiceUnavailableException  machine-service injoignable (503)
     */
    void checkMachineExists(Long machineId);
}
