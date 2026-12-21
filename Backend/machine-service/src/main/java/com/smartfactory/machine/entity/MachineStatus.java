package com.smartfactory.machine.entity;

/**
 * Énumération représentant les différents états possibles d'une machine
 */
public enum MachineStatus {
    /**
     * Machine en cours de fonctionnement
     */
    RUNNING,
    
    /**
     * Machine arrêtée
     */
    STOPPED,
    
    /**
     * Machine en maintenance
     */
    MAINTENANCE
}
