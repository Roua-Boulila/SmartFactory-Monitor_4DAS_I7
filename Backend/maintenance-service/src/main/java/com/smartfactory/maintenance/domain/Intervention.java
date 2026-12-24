package com.smartfactory.maintenance.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Intervention de maintenance. Les transitions de statut sont codees ici :
 * <pre>
 * EN_ATTENTE_PIECES <-> PLANIFIEE -> AFFECTEE -> EN_COURS -> TERMINEE
 *        (ANNULEE possible avant le demarrage)
 * </pre>
 * idMachine, idAlerte, idTechnicien et creePar sont de simples identifiants : ils appartiennent a d'autres
 * microservices (pas de cle etrangere entre bases).
 */
@Entity
@Table(name = "interventions",
        uniqueConstraints = @UniqueConstraint(name = "uk_intervention_alerte", columnNames = "id_alerte"))
public class Intervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_machine", nullable = false)
    private Long idMachine;

    /** Facultatif (vide pour une maintenance preventive) et unique : une alerte ne cree qu'une intervention. */
    @Column(name = "id_alerte")
    private Long idAlerte;

    @Column(name = "id_technicien")
    private Long idTechnicien;

    @Column(name = "cree_par")
    private Long creePar;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeIntervention type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrioriteIntervention priorite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutIntervention statut;

    @Column(name = "date_planifiee")
    private LocalDate datePlanifiee;

    @Column(name = "date_debut")
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    /** Verrouillage optimiste : evite deux transitions concurrentes sur la meme intervention. */
    @Version
    private Long version;

    @OneToOne(mappedBy = "intervention", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private RapportIntervention rapport;

    @OneToMany(mappedBy = "intervention", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PieceDemandee> pieces = new ArrayList<>();

    protected Intervention() {
        // requis par JPA
    }

    public Intervention(Long idMachine, Long idAlerte, String titre, String description, TypeIntervention type,
                        PrioriteIntervention priorite, LocalDate datePlanifiee, Long creePar) {
        this.idMachine = Objects.requireNonNull(idMachine, "idMachine");
        this.idAlerte = idAlerte;
        this.titre = Objects.requireNonNull(titre, "titre");
        this.description = description;
        this.type = Objects.requireNonNull(type, "type");
        this.priorite = Objects.requireNonNull(priorite, "priorite");
        this.datePlanifiee = datePlanifiee;
        this.creePar = creePar;
        this.statut = StatutIntervention.PLANIFIEE;
    }

    @PrePersist
    void avantInsertion() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        if (statut == null) {
            statut = StatutIntervention.PLANIFIEE;
        }
    }

    // ------------------------------------------------------------------ pieces

    /** Une piece demandee deux fois donne une seule ligne : une seule reservation active est permise par piece. */
    public void ajouterPiece(Long idPiece, int quantite) {
        for (PieceDemandee p : pieces) {
            if (p.getIdPiece().equals(idPiece)) {
                p.ajouterQuantite(quantite);
                return;
            }
        }
        pieces.add(new PieceDemandee(this, idPiece, quantite));
    }

    // ------------------------------------------------------------------ transitions

    /** PLANIFIEE (ou AFFECTEE, pour changer de technicien) -> AFFECTEE. */
    public void affecter(Long idTechnicien) {
        if (statut != StatutIntervention.PLANIFIEE && statut != StatutIntervention.AFFECTEE) {
            throw new InvalidTransitionException("affecter", statut);
        }
        this.idTechnicien = Objects.requireNonNull(idTechnicien, "idTechnicien");
        this.statut = StatutIntervention.AFFECTEE;
    }

    /** PLANIFIEE -> EN_ATTENTE_PIECES (stock insuffisant ou Spare Parts Service indisponible). */
    public void mettreEnAttentePieces() {
        if (statut != StatutIntervention.PLANIFIEE && statut != StatutIntervention.EN_ATTENTE_PIECES) {
            throw new InvalidTransitionException("mettreEnAttentePieces", statut);
        }
        this.statut = StatutIntervention.EN_ATTENTE_PIECES;
    }

    /** EN_ATTENTE_PIECES -> PLANIFIEE (la reservation des pieces a enfin reussi). */
    public void confirmerPieces() {
        if (statut != StatutIntervention.EN_ATTENTE_PIECES) {
            throw new InvalidTransitionException("confirmerPieces", statut);
        }
        this.statut = StatutIntervention.PLANIFIEE;
    }

    /** AFFECTEE -> EN_COURS. */
    public void demarrer() {
        if (statut != StatutIntervention.AFFECTEE) {
            throw new InvalidTransitionException("demarrer", statut);
        }
        this.statut = StatutIntervention.EN_COURS;
        this.dateDebut = LocalDateTime.now();
    }

    /** EN_COURS -> TERMINEE, avec un rapport obligatoire. */
    public void terminer(RapportIntervention rapport) {
        if (statut != StatutIntervention.EN_COURS) {
            throw new InvalidTransitionException("terminer", statut);
        }
        Objects.requireNonNull(rapport, "rapport");
        rapport.setIntervention(this);
        this.rapport = rapport;
        this.statut = StatutIntervention.TERMINEE;
        this.dateFin = LocalDateTime.now();
    }

    /** PLANIFIEE, EN_ATTENTE_PIECES ou AFFECTEE -> ANNULEE (impossible une fois demarree). */
    public void annuler() {
        if (statut != StatutIntervention.PLANIFIEE
                && statut != StatutIntervention.EN_ATTENTE_PIECES
                && statut != StatutIntervention.AFFECTEE) {
            throw new InvalidTransitionException("annuler", statut);
        }
        this.statut = StatutIntervention.ANNULEE;
    }

    /** Modification des informations : impossible une fois l'intervention demarree, terminee ou annulee. */
    public void modifier(String titre, String description, PrioriteIntervention priorite, LocalDate datePlanifiee) {
        if (statut == StatutIntervention.EN_COURS || statut == StatutIntervention.TERMINEE
                || statut == StatutIntervention.ANNULEE) {
            throw new InvalidTransitionException("modifier", statut);
        }
        this.titre = Objects.requireNonNull(titre, "titre");
        this.description = description;
        this.priorite = Objects.requireNonNull(priorite, "priorite");
        this.datePlanifiee = datePlanifiee;
    }

    // ------------------------------------------------------------------ getters

    public Long getId() {
        return id;
    }

    public Long getIdMachine() {
        return idMachine;
    }

    public Long getIdAlerte() {
        return idAlerte;
    }

    public Long getIdTechnicien() {
        return idTechnicien;
    }

    public Long getCreePar() {
        return creePar;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public TypeIntervention getType() {
        return type;
    }

    public PrioriteIntervention getPriorite() {
        return priorite;
    }

    public StatutIntervention getStatut() {
        return statut;
    }

    public LocalDate getDatePlanifiee() {
        return datePlanifiee;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public RapportIntervention getRapport() {
        return rapport;
    }

    public List<PieceDemandee> getPieces() {
        return Collections.unmodifiableList(pieces);
    }
}
