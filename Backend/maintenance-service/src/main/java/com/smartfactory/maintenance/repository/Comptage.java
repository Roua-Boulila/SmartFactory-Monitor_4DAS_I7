package com.smartfactory.maintenance.repository;

import com.smartfactory.maintenance.domain.PrioriteIntervention;
import com.smartfactory.maintenance.domain.StatutIntervention;
import com.smartfactory.maintenance.domain.TypeIntervention;

/** Nombre d'interventions pour une combinaison statut / type / priorite. */
public record Comptage(StatutIntervention statut, TypeIntervention type, PrioriteIntervention priorite,
                       Long nombre) {
}
