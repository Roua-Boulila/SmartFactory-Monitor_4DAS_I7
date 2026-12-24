package com.smartfactory.maintenance.web;

import com.smartfactory.maintenance.domain.InvalidTransitionException;
import com.smartfactory.maintenance.domain.PrioriteIntervention;
import com.smartfactory.maintenance.domain.StatutIntervention;
import com.smartfactory.maintenance.domain.TypeIntervention;
import com.smartfactory.maintenance.dto.InterventionRequest;
import com.smartfactory.maintenance.dto.InterventionResponse;
import com.smartfactory.maintenance.exception.GlobalExceptionHandler;
import com.smartfactory.maintenance.exception.NotFoundException;
import com.smartfactory.maintenance.security.Actor;
import com.smartfactory.maintenance.security.CurrentUserProvider;
import com.smartfactory.maintenance.service.InterventionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Test de la couche web seule (sans contexte Spring complet, sans base ni Kafka). */
@ExtendWith(MockitoExtension.class)
class InterventionControllerTest {

    private static final String JSON_VALIDE = """
            {"idMachine":1,"titre":"Remplacer le roulement","type":"CORRECTIVE",
             "priorite":"ELEVEE","datePlanifiee":"2026-12-10"}""";

    private static final String JSON_TITRE_VIDE = """
            {"idMachine":1,"titre":"","type":"CORRECTIVE","priorite":"ELEVEE"}""";

    @Mock
    InterventionService service;
    @Mock
    CurrentUserProvider currentUser;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        lenient().when(currentUser.current()).thenReturn(new Actor(1L, Set.of("MANAGER")));
        mvc = MockMvcBuilders.standaloneSetup(new InterventionController(service, currentUser))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static InterventionResponse reponse(Long id, StatutIntervention statut) {
        return new InterventionResponse(id, 1L, null, null, 1L, "Remplacer le roulement", null,
                TypeIntervention.CORRECTIVE, PrioriteIntervention.ELEVEE, statut, LocalDate.of(2026, 12, 10),
                null, null, null, List.of(), null);
    }

    @Test
    void creer_donneesValides_renvoie201EtLocation() throws Exception {
        when(service.creer(any(InterventionRequest.class), any(Actor.class)))
                .thenReturn(reponse(10L, StatutIntervention.PLANIFIEE));

        mvc.perform(post("/api/interventions").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/interventions/10")))
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"));
    }

    @Test
    void creer_titreVide_renvoie400AuFormatProblemDetails() throws Exception {
        mvc.perform(post("/api/interventions").contentType(MediaType.APPLICATION_JSON).content(JSON_TITRE_VIDE))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.titre").exists());
    }

    @Test
    void consulter_interventionInconnue_renvoie404() throws Exception {
        when(service.consulter(eq(99L), any(Actor.class)))
                .thenThrow(new NotFoundException("Intervention 99 introuvable"));

        mvc.perform(get("/api/interventions/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    @Test
    void demarrer_transitionInterdite_renvoie409() throws Exception {
        when(service.demarrer(eq(5L), any(Actor.class)))
                .thenThrow(new InvalidTransitionException("demarrer", StatutIntervention.PLANIFIEE));

        mvc.perform(patch("/api/interventions/5/start"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"));
    }

    @Test
    void lister_renvoieLaPageEtLeNombreTotal() throws Exception {
        when(service.rechercher(null, null, null, 1, 2)).thenReturn(new PageImpl<>(
                List.of(reponse(10L, StatutIntervention.PLANIFIEE)), PageRequest.of(1, 2), 3));

        mvc.perform(get("/api/interventions").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "3"))
                .andExpect(jsonPath("$[0].id").value(10));
    }

    @Test
    void lister_paginationInvalide_renvoie400() throws Exception {
        mvc.perform(get("/api/interventions").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/interventions").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/interventions").param("page", "-1")).andExpect(status().isBadRequest());
    }

    @Test
    void lister_statutInvalide_renvoie400() throws Exception {
        mvc.perform(get("/api/interventions").param("status", "BLABLA"))
                .andExpect(status().isBadRequest());
    }
}
