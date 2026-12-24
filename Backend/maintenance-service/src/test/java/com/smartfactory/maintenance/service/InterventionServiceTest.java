package com.smartfactory.maintenance.service;

import com.smartfactory.maintenance.client.IntegrationProperties;
import com.smartfactory.maintenance.client.MachineClient;
import com.smartfactory.maintenance.client.MachineDto;
import com.smartfactory.maintenance.client.ReservationRequest;
import com.smartfactory.maintenance.client.ReservationResponse;
import com.smartfactory.maintenance.client.SparePartsClient;
import com.smartfactory.maintenance.client.UserClient;
import com.smartfactory.maintenance.client.UserDto;
import com.smartfactory.maintenance.domain.Intervention;
import com.smartfactory.maintenance.domain.PrioriteIntervention;
import com.smartfactory.maintenance.domain.StatutIntervention;
import com.smartfactory.maintenance.domain.TypeIntervention;
import com.smartfactory.maintenance.dto.InterventionRequest;
import com.smartfactory.maintenance.dto.InterventionResponse;
import com.smartfactory.maintenance.dto.PieceRequest;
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
import com.smartfactory.maintenance.security.Actor;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import feign.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterventionServiceTest {

    @Mock
    InterventionRepository repository;
    @Mock
    MachineClient machineClient;
    @Mock
    UserClient userClient;
    @Mock
    SparePartsClient sparePartsClient;
    @Mock
    ApplicationEventPublisher events;

    private InterventionService service;
    private final Actor manager = new Actor(1L, Set.of("MANAGER"));

    @BeforeEach
    void setUp() {
        service = new InterventionService(repository, machineClient, userClient, sparePartsClient,
                new IntegrationProperties(true, true, true), events, "HIGH");
    }

    // ------------------------------------------------------------------ outils

    private static FeignException feignError(int status) {
        Request request = Request.create(Request.HttpMethod.GET, "/test", Map.of(), null,
                StandardCharsets.UTF_8, new RequestTemplate());
        Response response = Response.builder().status(status).reason("test").request(request)
                .headers(Map.of()).build();
        return FeignException.errorStatus("Client#method", response);
    }

    private static Answer<Intervention> attribuerId() {
        return invocation -> {
            Intervention i = invocation.getArgument(0);
            ReflectionTestUtils.setField(i, "id", 10L);
            return i;
        };
    }

    private static InterventionRequest requete(Long idAlerte, List<PieceRequest> pieces) {
        return new InterventionRequest(1L, idAlerte, "Remplacer le roulement", "Convoyeur 3",
                TypeIntervention.CORRECTIVE, PrioriteIntervention.ELEVEE, LocalDate.of(2026, 12, 10), pieces);
    }

    private static Intervention interventionEnCours(Long id, Long idTechnicien) {
        Intervention i = new Intervention(1L, null, "Titre", null, TypeIntervention.PREVENTIVE,
                PrioriteIntervention.MOYENNE, null, 1L);
        ReflectionTestUtils.setField(i, "id", id);
        i.affecter(idTechnicien);
        i.demarrer();
        return i;
    }

    // ------------------------------------------------------------------ creation

    @Test
    void creer_sansPieces_estPlanifiee() {
        when(machineClient.getMachine(1L)).thenReturn(new MachineDto(1L, "RUNNING"));
        when(repository.saveAndFlush(any(Intervention.class))).thenAnswer(attribuerId());

        InterventionResponse r = service.creer(requete(null, null), manager);

        assertThat(r.id()).isEqualTo(10L);
        assertThat(r.statut()).isEqualTo(StatutIntervention.PLANIFIEE);
        assertThat(r.creePar()).isEqualTo(1L);
        verifyNoInteractions(sparePartsClient);
    }

    @Test
    void creer_stockDisponible_resteePlanifiee() {
        when(machineClient.getMachine(1L)).thenReturn(new MachineDto(1L, "RUNNING"));
        when(repository.saveAndFlush(any(Intervention.class))).thenAnswer(attribuerId());
        when(sparePartsClient.reserver(any(ReservationRequest.class))).thenReturn(new ReservationResponse(5L, 3L, "RESERVEE"));

        InterventionResponse r = service.creer(requete(null, List.of(new PieceRequest(3L, 2))), manager);

        assertThat(r.statut()).isEqualTo(StatutIntervention.PLANIFIEE);
        assertThat(r.pieces()).hasSize(1);
    }

    @Test
    void creer_stockInsuffisant_passeEnAttentePieces() {
        when(machineClient.getMachine(1L)).thenReturn(new MachineDto(1L, "RUNNING"));
        when(repository.saveAndFlush(any(Intervention.class))).thenAnswer(attribuerId());
        when(sparePartsClient.reserver(any(ReservationRequest.class))).thenThrow(feignError(409));

        InterventionResponse r = service.creer(requete(null, List.of(new PieceRequest(3L, 2))), manager);

        assertThat(r.statut()).isEqualTo(StatutIntervention.EN_ATTENTE_PIECES);
    }

    @Test
    void creer_sparePartsIndisponible_passeEnAttentePieces() {
        when(machineClient.getMachine(1L)).thenReturn(new MachineDto(1L, "RUNNING"));
        when(repository.saveAndFlush(any(Intervention.class))).thenAnswer(attribuerId());
        when(sparePartsClient.reserver(any(ReservationRequest.class))).thenThrow(feignError(503));

        InterventionResponse r = service.creer(requete(null, List.of(new PieceRequest(3L, 2))), manager);

        assertThat(r.statut()).isEqualTo(StatutIntervention.EN_ATTENTE_PIECES);
    }

    @Test
    void creer_machineIntrouvable_renvoieNotFound() {
        when(machineClient.getMachine(1L)).thenThrow(feignError(404));

        assertThatThrownBy(() -> service.creer(requete(null, null), manager))
                .isInstanceOf(NotFoundException.class);
        verify(repository, never()).saveAndFlush(any(Intervention.class));
    }

    @Test
    void creer_machineServiceIndisponible_renvoieErreur503() {
        when(machineClient.getMachine(1L)).thenThrow(feignError(503));

        assertThatThrownBy(() -> service.creer(requete(null, null), manager))
                .isInstanceOf(RemoteServiceUnavailableException.class);
    }

    @Test
    void creer_alerteDejaTraitee_renvoieConflit() {
        when(machineClient.getMachine(1L)).thenReturn(new MachineDto(1L, "RUNNING"));
        when(repository.existsByIdAlerte(12L)).thenReturn(true);

        assertThatThrownBy(() -> service.creer(requete(12L, null), manager))
                .isInstanceOf(ConflictException.class);
        verify(repository, never()).saveAndFlush(any(Intervention.class));
    }

    // ------------------------------------------------------------------ pieces

    private static Intervention avecPieces(boolean enAttente) {
        Intervention i = new Intervention(1L, null, "Titre", null, TypeIntervention.CORRECTIVE,
                PrioriteIntervention.MOYENNE, null, 1L);
        ReflectionTestUtils.setField(i, "id", 5L);
        i.ajouterPiece(3L, 2);
        i.ajouterPiece(4L, 1);
        if (enAttente) {
            i.mettreEnAttentePieces();
        }
        return i;
    }

    @Test
    void creer_envoieUneRequeteParPieceEtRegroupeLesDoublons() {
        when(machineClient.getMachine(1L)).thenReturn(new MachineDto(1L, "RUNNING"));
        when(repository.saveAndFlush(any(Intervention.class))).thenAnswer(attribuerId());

        service.creer(requete(null, List.of(new PieceRequest(3L, 2), new PieceRequest(4L, 1),
                new PieceRequest(3L, 5))), manager);

        verify(sparePartsClient).reserver(new ReservationRequest(3L, 10L, 7));
        verify(sparePartsClient).reserver(new ReservationRequest(4L, 10L, 1));
        verify(sparePartsClient, times(2)).reserver(any());
    }

    @Test
    void creer_pieceInconnue_libereLesPiecesDejaReservees() {
        when(machineClient.getMachine(1L)).thenReturn(new MachineDto(1L, "RUNNING"));
        when(repository.saveAndFlush(any(Intervention.class))).thenAnswer(attribuerId());
        when(sparePartsClient.reserver(new ReservationRequest(3L, 10L, 2)))
                .thenReturn(new ReservationResponse(50L, 3L, "RESERVEE"));
        when(sparePartsClient.reserver(new ReservationRequest(99L, 10L, 1))).thenThrow(feignError(404));
        when(sparePartsClient.lister(10L)).thenReturn(List.of(new ReservationResponse(50L, 3L, "RESERVEE")));

        assertThatThrownBy(() -> service.creer(
                requete(null, List.of(new PieceRequest(3L, 2), new PieceRequest(99L, 1))), manager))
                .isInstanceOf(NotFoundException.class);
        verify(sparePartsClient).annuler(50L);
    }

    @Test
    void relancerReservation_neReserveQueLesPiecesManquantes() {
        when(repository.findById(5L)).thenReturn(Optional.of(avecPieces(true)));
        when(sparePartsClient.lister(5L)).thenReturn(List.of(new ReservationResponse(50L, 3L, "RESERVEE"),
                new ReservationResponse(51L, 4L, "ANNULEE")));

        InterventionResponse r = service.relancerReservation(5L);

        assertThat(r.statut()).isEqualTo(StatutIntervention.PLANIFIEE);
        verify(sparePartsClient, times(1)).reserver(any());
        verify(sparePartsClient).reserver(new ReservationRequest(4L, 5L, 1));
    }

    @Test
    void annuler_libereUniquementLesReservationsActives() {
        when(repository.findById(5L)).thenReturn(Optional.of(avecPieces(false)));
        when(sparePartsClient.lister(5L)).thenReturn(List.of(new ReservationResponse(50L, 3L, "RESERVEE"),
                new ReservationResponse(51L, 4L, "ANNULEE")));

        assertThat(service.annuler(5L).statut()).isEqualTo(StatutIntervention.ANNULEE);
        verify(sparePartsClient).annuler(50L);
        verify(sparePartsClient, never()).annuler(51L);
    }

    @Test
    void annuler_sparePartsIndisponible_renvoieErreur503() {
        when(repository.findById(5L)).thenReturn(Optional.of(avecPieces(false)));
        when(sparePartsClient.lister(5L)).thenThrow(feignError(503));

        assertThatThrownBy(() -> service.annuler(5L)).isInstanceOf(RemoteServiceUnavailableException.class);
    }

    // ------------------------------------------------------------------ statistiques

    @Test
    void statistiques_additionneParCritereEtGardeLesZeros() {
        when(repository.compter(1L)).thenReturn(List.of(
                new Comptage(StatutIntervention.TERMINEE, TypeIntervention.CORRECTIVE,
                        PrioriteIntervention.ELEVEE, 2L),
                new Comptage(StatutIntervention.TERMINEE, TypeIntervention.PREVENTIVE,
                        PrioriteIntervention.FAIBLE, 3L)));
        when(repository.dureeMoyenneMinutes(1L)).thenReturn(42.5);

        StatistiquesResponse s = service.statistiques(1L);

        assertThat(s.total()).isEqualTo(5);
        assertThat(s.parStatut()).containsEntry(StatutIntervention.TERMINEE, 5L)
                .containsEntry(StatutIntervention.ANNULEE, 0L);
        assertThat(s.parType()).containsEntry(TypeIntervention.CORRECTIVE, 2L);
        assertThat(s.dureeMoyenneMinutes()).isEqualTo(42.5);
    }

    // ------------------------------------------------------------------ affectation

    @Test
    void affecter_technicienValide_passeEnAffectee() {
        Intervention i = new Intervention(1L, null, "Titre", null, TypeIntervention.PREVENTIVE,
                PrioriteIntervention.MOYENNE, null, 1L);
        when(repository.findById(5L)).thenReturn(Optional.of(i));
        when(userClient.getUser(7L)).thenReturn(new UserDto(7L, "tech1", "TECHNICIAN", true));

        InterventionResponse r = service.affecter(5L, 7L);

        assertThat(r.statut()).isEqualTo(StatutIntervention.AFFECTEE);
        assertThat(r.idTechnicien()).isEqualTo(7L);
    }

    @Test
    void affecter_utilisateurNonTechnicien_renvoieConflit() {
        Intervention i = new Intervention(1L, null, "Titre", null, TypeIntervention.PREVENTIVE,
                PrioriteIntervention.MOYENNE, null, 1L);
        when(repository.findById(5L)).thenReturn(Optional.of(i));
        when(userClient.getUser(8L)).thenReturn(new UserDto(8L, "chef", "MANAGER", true));

        assertThatThrownBy(() -> service.affecter(5L, 8L)).isInstanceOf(ConflictException.class);
    }

    // ------------------------------------------------------------------ execution

    @Test
    void terminer_publieEvenementEtPasseEnTerminee() {
        Intervention i = interventionEnCours(5L, 7L);
        when(repository.findById(5L)).thenReturn(Optional.of(i));

        InterventionResponse r = service.terminer(5L, new ReportRequest("Roulement remplace", "Remontage", 45),
                new Actor(7L, Set.of("TECHNICIAN")));

        assertThat(r.statut()).isEqualTo(StatutIntervention.TERMINEE);
        assertThat(r.rapport()).isNotNull();
        verify(events).publishEvent(any(InterventionTermineeEvent.class));
    }

    @Test
    void demarrer_interventionDUnAutreTechnicien_estInterdit() {
        Intervention i = new Intervention(1L, null, "Titre", null, TypeIntervention.PREVENTIVE,
                PrioriteIntervention.MOYENNE, null, 1L);
        i.affecter(7L);
        when(repository.findById(5L)).thenReturn(Optional.of(i));

        assertThatThrownBy(() -> service.demarrer(5L, new Actor(99L, Set.of("TECHNICIAN"))))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    // ------------------------------------------------------------------ Kafka : alert.created

    @Test
    void creerDepuisAlerte_graviteCritique_creeInterventionCorrectivePrioriteCritique() {
        when(repository.existsByIdAlerte(12L)).thenReturn(false);

        service.creerDepuisAlerte(new AlertCreatedEvent(12L, 1L, "CRITICAL", "Temperature depassee"));

        ArgumentCaptor<Intervention> captor = ArgumentCaptor.forClass(Intervention.class);
        verify(repository).saveAndFlush(captor.capture());
        Intervention cree = captor.getValue();
        assertThat(cree.getType()).isEqualTo(TypeIntervention.CORRECTIVE);
        assertThat(cree.getPriorite()).isEqualTo(PrioriteIntervention.CRITIQUE);
        assertThat(cree.getIdAlerte()).isEqualTo(12L);
        assertThat(cree.getIdMachine()).isEqualTo(1L);
    }

    @Test
    void creerDepuisAlerte_alerteDejaTraitee_neCreeRien() {
        when(repository.existsByIdAlerte(12L)).thenReturn(true);

        service.creerDepuisAlerte(new AlertCreatedEvent(12L, 1L, "HIGH", "Vibration"));

        verify(repository, never()).saveAndFlush(any(Intervention.class));
    }

    @Test
    void creerDepuisAlerte_graviteInferieureAuSeuil_estIgnoree() {
        service.creerDepuisAlerte(new AlertCreatedEvent(13L, 1L, "LOW", "Mineur"));

        verifyNoInteractions(repository);
    }
}
