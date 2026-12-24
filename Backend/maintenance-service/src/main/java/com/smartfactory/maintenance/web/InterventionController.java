package com.smartfactory.maintenance.web;

import com.smartfactory.maintenance.domain.StatutIntervention;
import com.smartfactory.maintenance.dto.AssignRequest;
import com.smartfactory.maintenance.dto.InterventionRequest;
import com.smartfactory.maintenance.dto.InterventionResponse;
import com.smartfactory.maintenance.dto.InterventionUpdateRequest;
import com.smartfactory.maintenance.dto.ReportRequest;
import com.smartfactory.maintenance.dto.StatistiquesResponse;
import com.smartfactory.maintenance.security.CurrentUserProvider;
import com.smartfactory.maintenance.service.InterventionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/interventions")
@Tag(name = "Interventions", description = "Planification et suivi des interventions de maintenance")
public class InterventionController {

    private final InterventionService service;
    private final CurrentUserProvider currentUser;

    public InterventionController(InterventionService service, CurrentUserProvider currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping
    @Operation(summary = "Planifier une intervention",
            description = "Verifie la machine puis reserve les pieces demandees. Statut initial : PLANIFIEE, "
                    + "ou EN_ATTENTE_PIECES si le stock est insuffisant. Reponse 201 avec l'en-tete Location.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Intervention creee"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Machine ou piece introuvable"),
            @ApiResponse(responseCode = "409", description = "Une intervention existe deja pour cette alerte"),
            @ApiResponse(responseCode = "503", description = "Machine Service indisponible")})
    public ResponseEntity<InterventionResponse> creer(@Valid @RequestBody InterventionRequest request) {
        InterventionResponse created = service.creer(request, currentUser.current());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "Lister les interventions",
            description = "Filtres facultatifs ; les plus recentes d'abord. Resultat pagine : le nombre total "
                    + "d'interventions est dans l'en-tete X-Total-Count.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des interventions"),
            @ApiResponse(responseCode = "400", description = "Filtre ou pagination invalide")})
    public ResponseEntity<List<InterventionResponse>> lister(
            @RequestParam(name = "status", required = false) StatutIntervention status,
            @RequestParam(name = "machineId", required = false) Long machineId,
            @RequestParam(name = "technicianId", required = false) Long technicianId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        Page<InterventionResponse> resultat = service.rechercher(status, machineId, technicianId, page, size);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(resultat.getTotalElements()))
                .body(resultat.getContent());
    }

    @GetMapping("/stats")
    @Operation(summary = "Statistiques des interventions",
            description = "Totaux par statut, type et priorite, et duree moyenne. machineId est facultatif.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistiques calculees"),
            @ApiResponse(responseCode = "400", description = "Identifiant de machine invalide")})
    public StatistiquesResponse statistiques(
            @RequestParam(name = "machineId", required = false) Long machineId) {
        return service.statistiques(machineId);
    }

    @GetMapping("/me")
    @Operation(summary = "Consulter mes interventions",
            description = "Interventions du technicien connecte (identifiant lu dans le JWT).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Interventions du technicien connecte"),
            @ApiResponse(responseCode = "403", description = "Identifiant utilisateur absent du jeton")})
    public List<InterventionResponse> mesInterventions() {
        return service.mesInterventions(currentUser.current());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une intervention")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intervention trouvee"),
            @ApiResponse(responseCode = "403", description = "Intervention affectee a un autre technicien"),
            @ApiResponse(responseCode = "404", description = "Intervention introuvable")})
    public InterventionResponse consulter(@PathVariable Long id) {
        return service.consulter(id, currentUser.current());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une intervention",
            description = "Titre, description, priorite et date prevue. Impossible une fois demarree, terminee "
                    + "ou annulee.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intervention modifiee"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Intervention introuvable"),
            @ApiResponse(responseCode = "409", description = "Modification impossible dans ce statut")})
    public InterventionResponse modifier(@PathVariable Long id,
                                         @Valid @RequestBody InterventionUpdateRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Affecter un technicien",
            description = "Verifie aupres du User Service que l'utilisateur est un technicien actif. "
                    + "PLANIFIEE (ou AFFECTEE) vers AFFECTEE.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Technicien affecte"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Intervention ou utilisateur introuvable"),
            @ApiResponse(responseCode = "409", description = "Statut incompatible ou utilisateur non technicien"),
            @ApiResponse(responseCode = "503", description = "User Service indisponible")})
    public InterventionResponse affecter(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        return service.affecter(id, request.idTechnicien());
    }

    @PatchMapping("/{id}/start")
    @Operation(summary = "Demarrer l'intervention", description = "AFFECTEE vers EN_COURS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intervention demarree"),
            @ApiResponse(responseCode = "403", description = "Intervention affectee a un autre technicien"),
            @ApiResponse(responseCode = "404", description = "Intervention introuvable"),
            @ApiResponse(responseCode = "409", description = "Statut incompatible")})
    public InterventionResponse demarrer(@PathVariable Long id) {
        return service.demarrer(id, currentUser.current());
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Terminer l'intervention",
            description = "EN_COURS vers TERMINEE, avec un rapport. Publie intervention.closed sur Kafka.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intervention terminee"),
            @ApiResponse(responseCode = "400", description = "Rapport invalide"),
            @ApiResponse(responseCode = "403", description = "Intervention affectee a un autre technicien"),
            @ApiResponse(responseCode = "404", description = "Intervention introuvable"),
            @ApiResponse(responseCode = "409", description = "Statut incompatible")})
    public InterventionResponse terminer(@PathVariable Long id, @Valid @RequestBody ReportRequest report) {
        return service.terminer(id, report, currentUser.current());
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Annuler l'intervention", description = "Possible uniquement avant le demarrage. "
                    + "Libere les pieces reservees.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intervention annulee"),
            @ApiResponse(responseCode = "404", description = "Intervention introuvable"),
            @ApiResponse(responseCode = "409", description = "Statut incompatible"),
            @ApiResponse(responseCode = "503", description = "Spare Parts Service indisponible")})
    public InterventionResponse annuler(@PathVariable Long id) {
        return service.annuler(id);
    }

    @PostMapping("/{id}/reservation")
    @Operation(summary = "Relancer la reservation des pieces",
            description = "Pour une intervention EN_ATTENTE_PIECES : si la reservation reussit, "
                    + "elle repasse a PLANIFIEE.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reservation traitee (voir le statut retourne)"),
            @ApiResponse(responseCode = "404", description = "Intervention ou piece introuvable"),
            @ApiResponse(responseCode = "409", description = "Intervention pas en attente de pieces"),
            @ApiResponse(responseCode = "503", description = "Spare Parts Service indisponible")})
    public InterventionResponse relancerReservation(@PathVariable Long id) {
        return service.relancerReservation(id);
    }
}
