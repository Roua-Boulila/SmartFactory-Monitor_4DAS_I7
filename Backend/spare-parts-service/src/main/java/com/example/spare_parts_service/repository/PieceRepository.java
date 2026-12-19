package com.example.spare_parts_service.repository;

import com.example.spare_parts_service.entity.Piece;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PieceRepository extends JpaRepository<Piece, Long> {

    Optional<Piece> findByReference(String reference);

    boolean existsByReference(String reference);

    boolean existsByReferenceAndIdNot(String reference, Long id);

    List<Piece> findByNomContainingIgnoreCase(String nom);

    @Query("""
        SELECT p FROM Piece p
        WHERE p.quantiteEnStock - p.quantiteReservee <= p.seuilMinimum
    """)
    List<Piece> findPiecesEnStockFaible();
}