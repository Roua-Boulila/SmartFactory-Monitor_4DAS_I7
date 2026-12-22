package com.smartfactory.maintenance.repository;

import com.smartfactory.maintenance.domain.Intervention;
import com.smartfactory.maintenance.domain.StatutIntervention;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/** Filtres optionnels de la recherche d'interventions. */
public final class InterventionSpecifications {

    private InterventionSpecifications() {
    }

    public static Specification<Intervention> filtre(StatutIntervention statut, Long idMachine, Long idTechnicien) {
        return (root, query, cb) -> {
            List<Predicate> predicats = new ArrayList<>();
            if (statut != null) {
                predicats.add(cb.equal(root.get("statut"), statut));
            }
            if (idMachine != null) {
                predicats.add(cb.equal(root.get("idMachine"), idMachine));
            }
            if (idTechnicien != null) {
                predicats.add(cb.equal(root.get("idTechnicien"), idTechnicien));
            }
            return cb.and(predicats.toArray(new Predicate[0]));
        };
    }
}
