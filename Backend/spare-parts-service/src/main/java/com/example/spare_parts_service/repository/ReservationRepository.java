package com.example.spare_parts_service.repository;

import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.entity.Reservation;
import com.example.spare_parts_service.enums.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByPiece(Piece piece);

    List<Reservation> findByInterventionId(Long interventionId);

    List<Reservation> findByInterventionIdAndStatut(
            Long interventionId,
            StatutReservation statut
    );

    List<Reservation> findByStatut(StatutReservation statut);

    boolean existsByPieceIdAndInterventionIdAndStatut(
            Long pieceId,
            Long interventionId,
            StatutReservation statut
    );

    boolean existsByPieceId(Long pieceId);
}