package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.mouvement.MouvementStockRequest;
import com.example.spare_parts_service.dto.mouvement.MouvementStockResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.enums.SensAjustement;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.kafka.SparePartEventProducer;
import com.example.spare_parts_service.mapper.MouvementStockMapper;
import com.example.spare_parts_service.repository.MouvementStockRepository;
import com.example.spare_parts_service.repository.PieceRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
@Slf4j
public class MouvementStockService {

    private final MouvementStockRepository mouvementRepository;
    private final PieceRepository pieceRepository;
    private final MouvementStockMapper mouvementMapper;
    private final SparePartEventProducer eventProducer;

    public MouvementStockService(
            MouvementStockRepository mouvementRepository,
            PieceRepository pieceRepository,
            MouvementStockMapper mouvementMapper,
            SparePartEventProducer eventProducer) {
        this.mouvementRepository = mouvementRepository;
        this.pieceRepository = pieceRepository;
        this.mouvementMapper = mouvementMapper;
        this.eventProducer = eventProducer;
    }

    @Transactional(readOnly = true)
    public List<MouvementStockResponse> getAllMouvements() {
        return mouvementRepository.findAll().stream().map(mouvementMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MouvementStockResponse getMouvementById(Long id) {
        return mouvementMapper.toResponse(mouvementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mouvement introuvable")));
    }

    public MouvementStockResponse createMouvement(MouvementStockRequest request) {
        Piece piece = pieceRepository.findById(request.getPieceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pièce introuvable"));

        verifierSensAjustement(request);
        appliquerMouvement(piece, request);

        MouvementStock mouvement = mouvementMapper.toEntity(request);
        mouvement.setPiece(piece);
        MouvementStock saved = mouvementRepository.save(mouvement);

        // Publish Kafka event after successful DB save
        try {
            if (request.getType() == TypeMouvement.ENTREE) {
                eventProducer.publishStockIn(piece, request.getQuantite());
            } else if (request.getType() == TypeMouvement.SORTIE) {
                eventProducer.publishStockOut(piece, request.getQuantite(), request.getInterventionId());
            }
            // AJUSTEMENT: publishStockIn or publishStockOut depending on direction
            else if (request.getType() == TypeMouvement.AJUSTEMENT) {
                if (request.getSensAjustement() == SensAjustement.AUGMENTATION) {
                    eventProducer.publishStockIn(piece, request.getQuantite());
                } else {
                    eventProducer.publishStockOut(piece, request.getQuantite(), null);
                }
            }
        } catch (Exception e) {
            log.error("Failed to publish stock event for pieceId={}: {}", piece.getId(), e.getMessage(), e);
        }

        return mouvementMapper.toResponse(saved);
    }

    private void verifierSensAjustement(MouvementStockRequest request) {
        if (request.getType() == TypeMouvement.AJUSTEMENT && request.getSensAjustement() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le sens est obligatoire pour un ajustement");
        }
        if (request.getType() != TypeMouvement.AJUSTEMENT && request.getSensAjustement() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le sens est autorisé uniquement pour un ajustement");
        }
    }

    private void appliquerMouvement(Piece piece, MouvementStockRequest request) {
        int quantite = request.getQuantite();
        switch (request.getType()) {
            case ENTREE -> piece.setQuantiteEnStock(piece.getQuantiteEnStock() + quantite);
            case SORTIE -> {
                if (quantite > piece.getQuantiteDisponible()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock disponible insuffisant");
                }
                piece.setQuantiteEnStock(piece.getQuantiteEnStock() - quantite);
            }
            case AJUSTEMENT -> {
                if (request.getSensAjustement() == SensAjustement.AUGMENTATION) {
                    piece.setQuantiteEnStock(piece.getQuantiteEnStock() + quantite);
                } else {
                    int nouveau = piece.getQuantiteEnStock() - quantite;
                    if (nouveau < piece.getQuantiteReservee()) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Impossible de diminuer le stock sous la quantité réservée");
                    }
                    piece.setQuantiteEnStock(nouveau);
                }
            }
        }
        pieceRepository.save(piece);
    }
}
