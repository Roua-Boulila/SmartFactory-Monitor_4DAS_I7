package com.smartfactory.maintenance.dto;

import com.smartfactory.maintenance.domain.PrioriteIntervention;
import com.smartfactory.maintenance.domain.StatutIntervention;
import com.smartfactory.maintenance.domain.TypeIntervention;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record InterventionResponse(
        Long id,
        Long idMachine,
        Long idAlerte,
        Long idTechnicien,
        Long creePar,
        String titre,
        String description,
        TypeIntervention type,
        PrioriteIntervention priorite,
        StatutIntervention statut,
        LocalDate datePlanifiee,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        LocalDateTime dateCreation,
        List<PieceResponse> pieces,
        RapportResponse rapport) {
}
