package com.smartfactory.alertservice.exception;

import com.smartfactory.alertservice.enums.AlertStatus;

/**
 * Levée lors d'une transition de statut invalide sur une alerte (HTTP 400).
 * Exemple : tenter d'acquitter une alerte déjà RESOLVED.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(AlertStatus current, AlertStatus target) {
        super(String.format(
                "Transition de statut invalide : %s → %s. "
                + "Une alerte résolue ne peut pas être modifiée.",
                current, target));
    }
}
