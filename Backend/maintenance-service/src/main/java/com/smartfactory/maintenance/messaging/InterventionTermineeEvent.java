package com.smartfactory.maintenance.messaging;

import java.time.LocalDateTime;

/** Evenement interne (Spring) publie pendant la transaction ; le message Kafka part apres le commit. */
public record InterventionTermineeEvent(
        Long interventionId,
        Long idMachine,
        Long idAlerte,
        Long idTechnicien,
        LocalDateTime dateFin) {
}
