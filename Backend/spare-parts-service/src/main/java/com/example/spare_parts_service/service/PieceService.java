package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.piece.PieceRequest;
import com.example.spare_parts_service.dto.piece.PieceResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.kafka.SparePartEventProducer;
import com.example.spare_parts_service.mapper.PieceMapper;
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
public class PieceService {

    private final PieceRepository pieceRepository;
    private final PieceMapper pieceMapper;
    private final MouvementStockRepository mouvementRepository;
    private final ReservationRepository reservationRepository;
    private final SparePartEventProducer eventProducer;

    public PieceService(
            PieceRepository pieceRepository,
            PieceMapper pieceMapper,
            MouvementStockRepository mouvementRepository,
            ReservationRepository reservationRepository,
            SparePartEventProducer eventProducer) {
        this.pieceRepository = pieceRepository;
        this.pieceMapper = pieceMapper;
        this.mouvementRepository = mouvementRepository;
        this.reservationRepository = reservationRepository;
        this.eventProducer = eventProducer;
    }

    @Transactional(readOnly = true)
    public List<PieceResponse> getAllPieces() {
        return pieceRepository.findAll().stream().map(pieceMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PieceResponse getPieceById(Long id) {
        return pieceMapper.toResponse(findOrThrow(id));
    }

    public PieceResponse createPiece(PieceRequest request) {
        if (pieceRepository.existsByReference(request.getReference())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette référence existe déjà");
        }
        Piece piece = pieceMapper.toEntity(request);
        Piece saved = pieceRepository.save(piece);

        if (saved.getQuantiteEnStock() > 0) {
            mouvementRepository.save(new MouvementStock(
                    saved, TypeMouvement.ENTREE, saved.getQuantiteEnStock(),
                    null, "Stock initial", null));
        }

        try { eventProducer.publishPartCreated(saved); }
        catch (Exception e) { log.error("Failed to publish PART_CREATED for pieceId={}: {}", saved.getId(), e.getMessage(), e); }

        return pieceMapper.toResponse(saved);
    }

    public PieceResponse updatePiece(Long id, PieceRequest request) {
        Piece piece = findOrThrow(id);
        if (pieceRepository.existsByReferenceAndIdNot(request.getReference(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette référence existe déjà");
        }
        pieceMapper.updateEntityFromRequest(request, piece);
        return pieceMapper.toResponse(pieceRepository.save(piece));
    }

    public void deletePiece(Long id) {
        Piece piece = findOrThrow(id);
        if (mouvementRepository.existsByPieceId(id) || reservationRepository.existsByPieceId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer une pièce avec un historique");
        }
        pieceRepository.delete(piece);
    }

    @Transactional(readOnly = true)
    public List<PieceResponse> getPiecesEnStockFaible() {
        return pieceRepository.findPiecesEnStockFaible().stream().map(pieceMapper::toResponse).toList();
    }

    private Piece findOrThrow(Long id) {
        return pieceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pièce introuvable"));
    }
}
