
package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.reservation.ReservationRequest;
import com.example.spare_parts_service.dto.reservation.ReservationResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.entity.Reservation;
import com.example.spare_parts_service.enums.StatutReservation;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.mapper.ReservationMapper;
import com.example.spare_parts_service.repository.MouvementStockRepository;
import com.example.spare_parts_service.repository.PieceRepository;
import com.example.spare_parts_service.repository.ReservationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PieceRepository pieceRepository;
    private final MouvementStockRepository mouvementRepository;
    private final ReservationMapper reservationMapper;

    public ReservationService(
            ReservationRepository reservationRepository,
            PieceRepository pieceRepository,
            MouvementStockRepository mouvementRepository,
            ReservationMapper reservationMapper) {

        this.reservationRepository = reservationRepository;
        this.pieceRepository = pieceRepository;
        this.mouvementRepository = mouvementRepository;
        this.reservationMapper = reservationMapper;
    }

    // Récupérer toutes les réservations
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {

        return reservationRepository.findAll()
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    // Récupérer une réservation par son ID
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {

        Reservation reservation = trouverReservation(id);

        return reservationMapper.toResponse(reservation);
    }

    // Récupérer les réservations d'une intervention
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByIntervention(
            Long interventionId) {

        return reservationRepository
                .findByInterventionId(interventionId)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    // Créer une réservation
    public ReservationResponse createReservation(
            ReservationRequest request) {

        // Rechercher la pièce
        Piece piece = pieceRepository.findById(request.getPieceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pièce introuvable"));

        // Vérifier l'existence d'une réservation active
        boolean existe = reservationRepository
                .existsByPieceIdAndInterventionIdAndStatut(
                        piece.getId(),
                        request.getInterventionId(),
                        StatutReservation.RESERVEE);

        if (existe) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Une réservation active existe déjà pour cette pièce et cette intervention");
        }

        // Vérifier le stock disponible
        if (request.getQuantite() > piece.getQuantiteDisponible()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock disponible insuffisant");
        }

        // Augmenter la quantité réservée
        piece.setQuantiteReservee(
                piece.getQuantiteReservee() + request.getQuantite());

        pieceRepository.save(piece);

        // Créer la réservation
        Reservation reservation = reservationMapper.toEntity(request);
        reservation.setPiece(piece);
        reservation.setStatut(StatutReservation.RESERVEE);

        Reservation savedReservation =
                reservationRepository.save(reservation);

        return reservationMapper.toResponse(savedReservation);
    }

    // Annuler une réservation
    public ReservationResponse cancelReservation(Long id) {

        Reservation reservation = trouverReservation(id);

        verifierReservationActive(reservation);

        Piece piece = reservation.getPiece();

        // Libérer la quantité réservée
        piece.setQuantiteReservee(
                piece.getQuantiteReservee() - reservation.getQuantite());

        pieceRepository.save(piece);

        // Changer le statut
        reservation.setStatut(StatutReservation.ANNULEE);

        Reservation savedReservation =
                reservationRepository.save(reservation);

        return reservationMapper.toResponse(savedReservation);
    }

    // Consommer une réservation
    public ReservationResponse consumeReservation(Long id) {

        Reservation reservation = trouverReservation(id);

        verifierReservationActive(reservation);

        Piece piece = reservation.getPiece();

        int quantite = reservation.getQuantite();

        // Vérifier la cohérence du stock
        if (piece.getQuantiteEnStock() < quantite
                || piece.getQuantiteReservee() < quantite) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuffisant pour consommer cette réservation");
        }

        // Diminuer le stock physique et le stock réservé
        piece.setQuantiteEnStock(
                piece.getQuantiteEnStock() - quantite);

        piece.setQuantiteReservee(
                piece.getQuantiteReservee() - quantite);

        pieceRepository.save(piece);

        // Créer automatiquement un mouvement SORTIE
        MouvementStock mouvement = new MouvementStock();

        mouvement.setPiece(piece);
        mouvement.setType(TypeMouvement.SORTIE);
        mouvement.setQuantite(quantite);
        mouvement.setInterventionId(reservation.getInterventionId());
        mouvement.setMotif(
                "Consommation de la réservation " + reservation.getId());

        mouvementRepository.save(mouvement);

        // Changer le statut de la réservation
        reservation.setStatut(StatutReservation.CONSOMMEE);

        Reservation savedReservation =
                reservationRepository.save(reservation);

        return reservationMapper.toResponse(savedReservation);
    }

    // Rechercher une réservation
    private Reservation trouverReservation(Long id) {

        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Réservation introuvable"));
    }

    // Vérifier que la réservation est encore active
    private void verifierReservationActive(Reservation reservation) {

        if (reservation.getStatut() != StatutReservation.RESERVEE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette réservation n'est plus active");
        }
    }
}
