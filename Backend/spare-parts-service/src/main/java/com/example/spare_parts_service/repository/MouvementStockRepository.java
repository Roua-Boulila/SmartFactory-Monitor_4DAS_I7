package com.example.spare_parts_service.repository;

import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.enums.TypeMouvement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MouvementStockRepository
        extends JpaRepository<MouvementStock, Long> {

    List<MouvementStock> findByPieceIdOrderByDateMouvementDesc(Long pieceId);

    List<MouvementStock> findByType(TypeMouvement type);

    List<MouvementStock> findByInterventionId(Long interventionId);

    boolean existsByPieceId(Long pieceId);
}