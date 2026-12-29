package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.reservation.ReservationRequest;
import com.example.spare_parts_service.dto.reservation.ReservationResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.entity.Reservation;
import com.example.spare_parts_service.enums.StatutReservation;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.kafka.SparePartEventProducer;
import com.example.spare_parts_service.mapper.ReservationMapper;
import com.example.spare_parts_service.repository.MouvementStockRepository;
import com.example.spare_parts_service.repository.PieceRepository;
import com.example.spare_parts_service.repository.ReservationRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PieceRepository pieceRepository;
    private final MouvementStockRepository mouvementRepository;
    private final ReservationMapper reservationMapper;
    private final SparePartEventProducer eventProducer;

    public ReservationService(
            ReservationRepository reservationRepository,
            PieceRepository pieceRepository,
            MouvementStockRepository mouvementRepository,
            ReservationMapper reservationMapper,
            SparePartEventProducer eventProducer) {
        this.reservationRepository = reservationRepository;
        this.pieceRepository = pieceRepository;
        this.mouvementRepository = mouvementRepository;
        this.reservationMapper = reservationMapper;
        this.eventProducer = eventProducer;
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        return reservationMapper.toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByIntervention(Long interventionId) {
        return reservationRepository.findByInterventionId(interventionId)
                .stream().map(reservationMapper::toResponse).toList();
    }

    public ReservationResponse createReservation(ReservationRequest request) {
        Piece piece = pieceRepository.findById(request.getPieceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pièce introuvable"));

        if (reservationRepository.existsByPieceIdAndInterventionIdAndStatut(
                piece.getId(), request.getInterventionId(), StatutReservation.RESERVEE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une réservation active existe déjà pour cette pièce et cette intervention");
        }
        if (request.getQuantite() > piece.getQuantiteDisponible()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock disponible insuffisant");
        }

        piece.setQuantiteReservee(piece.getQuantiteReservee() + request.getQuantite());
        pieceRepository.save(piece);

        Reservation reservation = reservationMapper.toEntity(request);
        reservation.setPiece(piece);
        reservation.setStatut(StatutReservation.RESERVEE);
        Reservation saved = reservationRepository.save(reservation);

        try {
            eventProducer.publishReservationCreated(piece, request.getQuantite(), request.getInterventionId());
        } catch (Exception e) {
            log.error("Failed to publish RESERVATION_CREATED for pieceId={}: {}", piece.getId(), e.getMessage(), e);
        }

        return reservationMapper.toResponse(saved);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findOrThrow(id);
        verifierActive(reservation);
        Piece piece = reservation.getPiece();
        piece.setQuantiteReservee(piece.getQuantiteReservee() - reservation.getQuantite());
        pieceRepository.save(piece);
        reservation.setStatut(StatutReservation.ANNULEE);
        Reservation saved = reservationRepository.save(reservation);

        try {
            eventProducer.publishReservationReleased(piece, reservation.getQuantite(), reservation.getInterventionId());
        } catch (Exception e) {
            log.error("Failed to publish RESERVATION_RELEASED for pieceId={}: {}", piece.getId(), e.getMessage(), e);
        }

        return reservationMapper.toResponse(saved);
    }

    public ReservationResponse consumeReservation(Long id) {
        Reservation reservation = findOrThrow(id);
        verifierActive(reservation);
        Piece piece = reservation.getPiece();
        int quantite = reservation.getQuantite();

        if (piece.getQuantiteEnStock() < quantite || piece.getQuantiteReservee() < quantite) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuffisant pour consommer cette réservation");
        }

        piece.setQuantiteEnStock(piece.getQuantiteEnStock() - quantite);
        piece.setQuantiteReservee(piece.getQuantiteReservee() - quantite);
        pieceRepository.save(piece);

        MouvementStock mouvement = new MouvementStock();
        mouvement.setPiece(piece);
        mouvement.setType(TypeMouvement.SORTIE);
        mouvement.setQuantite(quantite);
        mouvement.setInterventionId(reservation.getInterventionId());
        mouvement.setMotif("Consommation de la réservation " + reservation.getId());
        mouvementRepository.save(mouvement);

        reservation.setStatut(StatutReservation.CONSOMMEE);
        Reservation saved = reservationRepository.save(reservation);

        try {
            eventProducer.publishStockOut(piece, quantite, reservation.getInterventionId());
        } catch (Exception e) {
            log.error("Failed to publish STOCK_OUT for pieceId={}: {}", piece.getId(), e.getMessage(), e);
        }

        return reservationMapper.toResponse(saved);
    }

    private Reservation findOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
    }

    private void verifierActive(Reservation reservation) {
        if (reservation.getStatut() != StatutReservation.RESERVEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette réservation n'est plus active");
        }
    }
}
