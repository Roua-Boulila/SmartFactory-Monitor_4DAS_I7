package com.smartfactory.maintenance.service;

import com.smartfactory.maintenance.domain.Intervention;
import com.smartfactory.maintenance.domain.RapportIntervention;
import com.smartfactory.maintenance.dto.InterventionResponse;
import com.smartfactory.maintenance.dto.PieceResponse;
import com.smartfactory.maintenance.dto.RapportResponse;

import java.util.List;

public final class InterventionMapper {

    private InterventionMapper() {
    }

    public static InterventionResponse toResponse(Intervention i) {
        List<PieceResponse> pieces = i.getPieces().stream()
                .map(p -> new PieceResponse(p.getIdPiece(), p.getQuantite()))
                .toList();
        RapportIntervention r = i.getRapport();
        RapportResponse rapport = r == null ? null
                : new RapportResponse(r.getResume(), r.getActionsRealisees(), r.getDureeMinutes(), r.getDateCreation());
        return new InterventionResponse(
                i.getId(), i.getIdMachine(), i.getIdAlerte(), i.getIdTechnicien(), i.getCreePar(),
                i.getTitre(), i.getDescription(), i.getType(), i.getPriorite(), i.getStatut(),
                i.getDatePlanifiee(), i.getDateDebut(), i.getDateFin(), i.getDateCreation(),
                pieces, rapport);
    }
}
