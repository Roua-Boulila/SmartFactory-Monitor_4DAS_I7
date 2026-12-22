package com.smartfactory.maintenance.domain;

/** Transition de statut interdite (renvoyee en 409 Conflict par l'API). */
public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException(String action, StatutIntervention statutActuel) {
        super("L'action '" + action + "' est impossible depuis le statut " + statutActuel);
    }
}
