package com.smartfactory.maintenance.service;

import com.smartfactory.maintenance.client.IntegrationProperties;
import com.smartfactory.maintenance.client.MachineClient;
import com.smartfactory.maintenance.client.ReservationRequest;
import com.smartfactory.maintenance.client.ReservationResponse;
import com.smartfactory.maintenance.client.SparePartsClient;
import com.smartfactory.maintenance.client.UserClient;
import com.smartfactory.maintenance.client.UserDto;
import com.smartfactory.maintenance.domain.Intervention;
import com.smartfactory.maintenance.domain.InvalidTransitionException;
import com.smartfactory.maintenance.domain.PieceDemandee;
import com.smartfactory.maintenance.domain.PrioriteIntervention;
import com.smartfactory.maintenance.domain.RapportIntervention;
import com.smartfactory.maintenance.domain.StatutIntervention;
import com.smartfactory.maintenance.domain.TypeIntervention;
import com.smartfactory.maintenance.dto.InterventionRequest;
import com.smartfactory.maintenance.dto.InterventionResponse;
import com.smartfactory.maintenance.dto.InterventionUpdateRequest;
import com.smartfactory.maintenance.dto.ReportRequest;
import com.smartfactory.maintenance.dto.StatistiquesResponse;
import com.smartfactory.maintenance.exception.ConflictException;
import com.smartfactory.maintenance.exception.ForbiddenOperationException;
import com.smartfactory.maintenance.exception.NotFoundException;
import com.smartfactory.maintenance.exception.RemoteServiceUnavailableException;
import com.smartfactory.maintenance.messaging.AlertCreatedEvent;
import com.smartfactory.maintenance.messaging.InterventionTermineeEvent;
import com.smartfactory.maintenance.repository.Comptage;
import com.smartfactory.maintenance.repository.InterventionRepository;
import com.smartfactory.maintenance.repository.InterventionSpecifications;
import com.smartfactory.maintenance.security.Actor;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InterventionService {

    private static final Logger log = LoggerFactory.getLogger(InterventionService.class);
    private static final Sort PLUS_RECENTES_D_ABORD = Sort.by(Sort.Direction.DESC, "dateCreation", "id");

    private final InterventionRepository repository;
    private final MachineClient machineClient;
    private final UserClient userClient;
    private final SparePartsClient sparePartsClient;
    private final IntegrationProperties integrations;
    private final ApplicationEventPublisher events;
    private final String minSeverity;

    public InterventionService(InterventionRepository repository,
                               MachineClient machineClient,
                               UserClient userClient,
                               SparePartsClient sparePartsClient,
                               IntegrationProperties integrations,
                               ApplicationEventPublisher events,
                               @Value("${app.alerts.min-severity:HIGH}") String minSeverity) {
        this.repository = repository;
        this.machineClient = machineClient;
        this.userClient = userClient;
        this.sparePartsClient = sparePartsClient;
        this.integrations = integrations;
        this.events = events;
        this.minSeverity = minSeverity;
    }

    // ================================================================== lecture

    @Transactional(readOnly = true)
    public Page<InterventionResponse> rechercher(StatutIntervention statut, Long idMachine, Long idTechnicien,
                                                 int page, int size) {
        return repository
                .findAll(InterventionSpecifications.filtre(statut, idMachine, idTechnicien),
                        PageRequest.of(page, size, PLUS_RECENTES_D_ABORD))
                .map(InterventionMapper::toResponse);
    }

    /** Statistiques sur toutes les interventions, ou sur celles d'une machine si idMachine est fourni. */
    @Transactional(readOnly = true)
    public StatistiquesResponse statistiques(Long idMachine) {
        List<Comptage> comptages = repository.compter(idMachine);
        return new StatistiquesResponse(
                comptages.stream().mapToLong(Comptage::nombre).sum(),
                totaux(comptages, StatutIntervention.class, Comptage::statut),
                totaux(comptages, TypeIntervention.class, Comptage::type),
                totaux(comptages, PrioriteIntervention.class, Comptage::priorite),
                repository.dureeMoyenneMinutes(idMachine));
    }

    @Transactional(readOnly = true)
    public List<InterventionResponse> mesInterventions(Actor actor) {
        if (actor.userId() == null) {
            throw new ForbiddenOperationException(
                    "L'identifiant de l'utilisateur est absent du jeton (voir app.security.user-id-claim)");
        }
        return repository
                .findAll(InterventionSpecifications.filtre(null, null, actor.userId()), PLUS_RECENTES_D_ABORD)
                .stream()
                .map(InterventionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InterventionResponse consulter(Long id, Actor actor) {
        Intervention i = trouver(id);
        verifierPropriete(i, actor);
        return InterventionMapper.toResponse(i);
    }

    // ================================================================== ecriture

    /** Planifie une intervention : verifie la machine, enregistre, puis reserve les pieces demandees. */
    @Transactional
    public InterventionResponse creer(InterventionRequest request, Actor actor) {
        verifierMachine(request.idMachine());
        if (request.idAlerte() != null && repository.existsByIdAlerte(request.idAlerte())) {
            throw new ConflictException("Une intervention existe deja pour l'alerte " + request.idAlerte());
        }
        Intervention intervention = new Intervention(request.idMachine(), request.idAlerte(), request.titre(),
                request.description(), request.type(), request.priorite(), request.datePlanifiee(),
                actor == null ? null : actor.userId());
        if (request.pieces() != null) {
            request.pieces().forEach(p -> intervention.ajouterPiece(p.idPiece(), p.quantite()));
        }
        Intervention saved = repository.saveAndFlush(intervention);
        if (!saved.getPieces().isEmpty()) {
            try {
                reserverPieces(saved);
            } catch (NotFoundException | RemoteServiceUnavailableException e) {
                // la creation est abandonnee : ne pas laisser de pieces bloquees pour une intervention inexistante
                try {
                    libererPieces(saved.getId());
                } catch (RemoteServiceUnavailableException echec) {
                    log.error("Reservations de l'intervention abandonnee {} non liberees", saved.getId(), echec);
                }
                throw e;
            }
        }
        return InterventionMapper.toResponse(saved);
    }

    @Transactional
    public InterventionResponse modifier(Long id, InterventionUpdateRequest request) {
        Intervention i = trouver(id);
        i.modifier(request.titre(), request.description(), request.priorite(), request.datePlanifiee());
        return InterventionMapper.toResponse(i);
    }

    @Transactional
    public InterventionResponse affecter(Long id, Long idTechnicien) {
        Intervention i = trouver(id);
        verifierTechnicien(idTechnicien);
        i.affecter(idTechnicien);
        return InterventionMapper.toResponse(i);
    }

    @Transactional
    public InterventionResponse demarrer(Long id, Actor actor) {
        Intervention i = trouver(id);
        verifierPropriete(i, actor);
        i.demarrer();
        return InterventionMapper.toResponse(i);
    }

    /** Cloture l'intervention avec son rapport et publie intervention.closed (apres le commit). */
    @Transactional
    public InterventionResponse terminer(Long id, ReportRequest report, Actor actor) {
        Intervention i = trouver(id);
        verifierPropriete(i, actor);
        i.terminer(new RapportIntervention(report.resume(), report.actionsRealisees(), report.dureeMinutes()));
        events.publishEvent(new InterventionTermineeEvent(
                i.getId(), i.getIdMachine(), i.getIdAlerte(), i.getIdTechnicien(), i.getDateFin()));
        return InterventionMapper.toResponse(i);
    }

    /** Annule l'intervention et libere ses pieces. Si le stock est injoignable : 503, rien n'est annule. */
    @Transactional
    public InterventionResponse annuler(Long id) {
        Intervention i = trouver(id);
        i.annuler();
        repository.flush(); // detecte un conflit de version avant de toucher au stock
        if (integrations.spareParts() && !i.getPieces().isEmpty()) {
            libererPieces(id);
        }
        return InterventionMapper.toResponse(i);
    }

    /** Relance la reservation des pieces d'une intervention EN_ATTENTE_PIECES. */
    @Transactional
    public InterventionResponse relancerReservation(Long id) {
        Intervention i = trouver(id);
        if (i.getStatut() != StatutIntervention.EN_ATTENTE_PIECES) {
            throw new InvalidTransitionException("relancer la reservation", i.getStatut());
        }
        if (i.getPieces().isEmpty()) {
            throw new ConflictException("Aucune piece n'est demandee pour l'intervention " + id);
        }
        reserverPieces(i);
        return InterventionMapper.toResponse(i);
    }

    // ================================================================== Kafka : alert.created

    /**
     * Cree une intervention corrective a partir d'une alerte. Idempotent : une alerte ne cree qu'une intervention,
     * meme si le message Kafka est recu deux fois. Volontairement sans @Transactional : l'eventuel doublon
     * concurrent (violation de la contrainte unique) est ainsi attrape proprement.
     */
    public void creerDepuisAlerte(AlertCreatedEvent event) {
        if (event == null || event.alertId() == null || event.machineId() == null) {
            log.warn("alert.created ignore : message incomplet ({})", event);
            return;
        }
        if (rang(event.severity()) < rang(minSeverity)) {
            log.info("Alerte {} ignoree : gravite {} inferieure au seuil {}", event.alertId(), event.severity(),
                    minSeverity);
            return;
        }
        if (repository.existsByIdAlerte(event.alertId())) {
            log.info("Alerte {} deja traitee : aucune nouvelle intervention", event.alertId());
            return;
        }
        Intervention i = new Intervention(event.machineId(), event.alertId(),
                "Intervention corrective - alerte " + event.alertId(), event.message(),
                TypeIntervention.CORRECTIVE, prioriteDepuis(event.severity()), null, null);
        try {
            repository.saveAndFlush(i);
            log.info("Intervention corrective creee pour l'alerte {} (machine {})", event.alertId(),
                    event.machineId());
        } catch (DataIntegrityViolationException e) {
            log.info("Alerte {} deja traitee (doublon concurrent ignore)", event.alertId());
        }
    }

    // ================================================================== integrations REST

    private void verifierMachine(Long idMachine) {
        if (!integrations.machine()) {
            return;
        }
        try {
            machineClient.getMachine(idMachine);
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Machine " + idMachine + " introuvable");
        } catch (FeignException e) {
            throw new RemoteServiceUnavailableException("machine-service", detail(e));
        }
    }

    private void verifierTechnicien(Long idTechnicien) {
        if (!integrations.user()) {
            return;
        }
        UserDto user;
        try {
            user = userClient.getUser(idTechnicien);
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Utilisateur " + idTechnicien + " introuvable");
        } catch (FeignException e) {
            throw new RemoteServiceUnavailableException("user-service", detail(e));
        }
        boolean estTechnicien = user != null && user.role() != null
                && user.role().toUpperCase(Locale.ROOT).endsWith("TECHNICIAN");
        boolean actif = user != null && !Boolean.FALSE.equals(user.enabled());
        if (!estTechnicien || !actif) {
            throw new ConflictException(
                    "L'utilisateur " + idTechnicien + " n'est pas un technicien actif");
        }
    }

    /**
     * Reserve les pieces aupres du Spare Parts Service, une requete par piece. Stock insuffisant (409) ou service
     * indisponible : l'intervention passe EN_ATTENTE_PIECES et pourra etre relancee ; les pieces deja reservees le
     * restent. Piece inconnue (404) : erreur 404.
     */
    private void reserverPieces(Intervention i) {
        if (!integrations.spareParts()) {
            log.info("Integration Spare Parts desactivee : reservation ignoree pour l'intervention {}", i.getId());
            if (i.getStatut() == StatutIntervention.EN_ATTENTE_PIECES) {
                i.confirmerPieces();
            }
            return;
        }
        try {
            // lors d'une relance, certaines pieces peuvent deja etre reservees
            Set<Long> dejaReservees = i.getStatut() == StatutIntervention.EN_ATTENTE_PIECES
                    ? reservationsActives(i.getId()).stream().map(ReservationResponse::pieceId)
                            .collect(Collectors.toSet())
                    : Set.of();
            for (PieceDemandee piece : i.getPieces()) {
                if (!dejaReservees.contains(piece.getIdPiece())) {
                    sparePartsClient.reserver(
                            new ReservationRequest(piece.getIdPiece(), i.getId(), piece.getQuantite()));
                }
            }
            if (i.getStatut() == StatutIntervention.EN_ATTENTE_PIECES) {
                i.confirmerPieces();
            }
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Une des pieces demandees est introuvable dans le Spare Parts Service");
        } catch (FeignException e) {
            int status = e.status();
            if (status == 409 || status >= 500 || status < 0) {
                log.warn("Reservation impossible pour l'intervention {} (statut {}) : EN_ATTENTE_PIECES",
                        i.getId(), status);
                i.mettreEnAttentePieces();
            } else {
                throw new RemoteServiceUnavailableException("spare-parts-service", detail(e));
            }
        }
    }

    /** Annule les reservations encore actives de l'intervention. Peut etre rappelee sans risque. */
    private void libererPieces(Long idIntervention) {
        try {
            for (ReservationResponse reservation : reservationsActives(idIntervention)) {
                try {
                    sparePartsClient.annuler(reservation.id());
                } catch (FeignException.Conflict | FeignException.NotFound e) {
                    log.info("Reservation {} deja inactive", reservation.id());
                }
            }
        } catch (FeignException e) {
            throw new RemoteServiceUnavailableException("spare-parts-service", detail(e));
        }
    }

    private List<ReservationResponse> reservationsActives(Long idIntervention) {
        return sparePartsClient.lister(idIntervention).stream().filter(ReservationResponse::active).toList();
    }

    // ================================================================== utilitaires

    private Intervention trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Intervention " + id + " introuvable"));
    }

    /** Un technicien simple ne peut agir que sur les interventions qui lui sont affectees. */
    private void verifierPropriete(Intervention i, Actor actor) {
        if (actor != null && actor.isTechnicianOnly()
                && (actor.userId() == null || !actor.userId().equals(i.getIdTechnicien()))) {
            throw new ForbiddenOperationException("Cette intervention n'est pas affectee a l'utilisateur connecte");
        }
    }

    /** Total par valeur de l'enum ; les valeurs sans intervention sont presentes avec 0. */
    private static <E extends Enum<E>> Map<E, Long> totaux(List<Comptage> comptages, Class<E> type,
                                                           Function<Comptage, E> critere) {
        Map<E, Long> totaux = new EnumMap<>(type);
        for (E valeur : type.getEnumConstants()) {
            totaux.put(valeur, 0L);
        }
        comptages.forEach(c -> totaux.merge(critere.apply(c), c.nombre(), Long::sum));
        return totaux;
    }

    private static String detail(FeignException e) {
        return e.status() < 0 ? "aucune reponse" : "statut HTTP " + e.status();
    }

    private static int rang(String severite) {
        if (severite == null) {
            return 0;
        }
        return switch (severite.toUpperCase(Locale.ROOT)) {
            case "LOW" -> 1;
            case "MEDIUM" -> 2;
            case "HIGH" -> 3;
            case "CRITICAL" -> 4;
            default -> 0;
        };
    }

    private static PrioriteIntervention prioriteDepuis(String severite) {
        return switch (rang(severite)) {
            case 1 -> PrioriteIntervention.FAIBLE;
            case 3 -> PrioriteIntervention.ELEVEE;
            case 4 -> PrioriteIntervention.CRITIQUE;
            default -> PrioriteIntervention.MOYENNE;
        };
    }
}
