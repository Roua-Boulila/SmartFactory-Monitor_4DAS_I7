package com.smartfactory.maintenance.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InterventionTest {

    private Intervention nouvelle() {
        return new Intervention(1L, null, "Remplacer le roulement", "Convoyeur 3", TypeIntervention.CORRECTIVE,
                PrioriteIntervention.MOYENNE, LocalDate.of(2026, 12, 10), 5L);
    }

    @Test
    void parcoursComplet_planifieeJusquaTerminee() {
        Intervention i = nouvelle();
        assertThat(i.getStatut()).isEqualTo(StatutIntervention.PLANIFIEE);

        i.affecter(7L);
        assertThat(i.getStatut()).isEqualTo(StatutIntervention.AFFECTEE);
        assertThat(i.getIdTechnicien()).isEqualTo(7L);

        i.demarrer();
        assertThat(i.getStatut()).isEqualTo(StatutIntervention.EN_COURS);
        assertThat(i.getDateDebut()).isNotNull();

        i.terminer(new RapportIntervention("Roulement remplace", "Demontage et remontage", 45));
        assertThat(i.getStatut()).isEqualTo(StatutIntervention.TERMINEE);
        assertThat(i.getDateFin()).isNotNull();
        assertThat(i.getRapport()).isNotNull();
    }

    @Test
    void demarrer_sansAffectation_estRefuse() {
        assertThatThrownBy(() -> nouvelle().demarrer()).isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void terminer_sansDemarrage_estRefuse() {
        Intervention i = nouvelle();
        i.affecter(7L);
        assertThatThrownBy(() -> i.terminer(new RapportIntervention("ok", null, 10)))
                .isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void annuler_avantDemarrage_estPossible() {
        Intervention planifiee = nouvelle();
        planifiee.annuler();
        assertThat(planifiee.getStatut()).isEqualTo(StatutIntervention.ANNULEE);

        Intervention affectee = nouvelle();
        affectee.affecter(7L);
        affectee.annuler();
        assertThat(affectee.getStatut()).isEqualTo(StatutIntervention.ANNULEE);
    }

    @Test
    void annuler_apresDemarrage_estRefuse() {
        Intervention i = nouvelle();
        i.affecter(7L);
        i.demarrer();
        assertThatThrownBy(i::annuler).isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void attentePieces_bloqueAffectation_puisConfirmationRepasseEnPlanifiee() {
        Intervention i = nouvelle();
        i.mettreEnAttentePieces();
        assertThat(i.getStatut()).isEqualTo(StatutIntervention.EN_ATTENTE_PIECES);
        assertThatThrownBy(() -> i.affecter(7L)).isInstanceOf(InvalidTransitionException.class);

        i.confirmerPieces();
        assertThat(i.getStatut()).isEqualTo(StatutIntervention.PLANIFIEE);
    }

    @Test
    void confirmerPieces_horsAttente_estRefuse() {
        assertThatThrownBy(() -> nouvelle().confirmerPieces()).isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void modifier_apresDemarrage_estRefuse() {
        Intervention i = nouvelle();
        i.affecter(7L);
        i.demarrer();
        assertThatThrownBy(() -> i.modifier("Nouveau titre", null, PrioriteIntervention.FAIBLE, null))
                .isInstanceOf(InvalidTransitionException.class);
    }
}
