
package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.piece.PieceRequest;
import com.example.spare_parts_service.dto.piece.PieceResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.mapper.PieceMapper;
import com.example.spare_parts_service.repository.PieceRepository;
import com.example.spare_parts_service.repository.MouvementStockRepository;
import com.example.spare_parts_service.repository.ReservationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class PieceService {

    private final PieceRepository pieceRepository;
    private final PieceMapper pieceMapper;
    private final MouvementStockRepository mouvementRepository;
    private final ReservationRepository reservationRepository;

    public PieceService(
            PieceRepository pieceRepository,
            PieceMapper pieceMapper,
            MouvementStockRepository mouvementRepository,
            ReservationRepository reservationRepository) {

        this.pieceRepository = pieceRepository;
        this.pieceMapper = pieceMapper;
        this.mouvementRepository = mouvementRepository;
        this.reservationRepository = reservationRepository;
    }

    // Récupérer toutes les pièces
    @Transactional(readOnly = true)
    public List<PieceResponse> getAllPieces() {

        return pieceRepository.findAll()
                .stream()
                .map(pieceMapper::toResponse)
                .toList();
    }

    // Récupérer une pièce par son ID
    @Transactional(readOnly = true)
    public PieceResponse getPieceById(Long id) {

        Piece piece = pieceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pièce introuvable"));

        return pieceMapper.toResponse(piece);
    }

    // Ajouter une nouvelle pièce.
    // Si un stock initial est fourni, un mouvement ENTREE « Stock initial » est enregistré :
    // la somme des mouvements explique ainsi toujours le stock physique.
    public PieceResponse createPiece(PieceRequest request) {

        if (pieceRepository.existsByReference(request.getReference())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Cette référence existe déjà");
        }

        Piece piece = pieceMapper.toEntity(request);

        Piece savedPiece = pieceRepository.save(piece);

        if (savedPiece.getQuantiteEnStock() > 0) {
            MouvementStock mouvement = new MouvementStock(
                    savedPiece,
                    TypeMouvement.ENTREE,
                    savedPiece.getQuantiteEnStock(),
                    null,
                    "Stock initial",
                    null);

            mouvementRepository.save(mouvement);
        }

        return pieceMapper.toResponse(savedPiece);
    }

    // Modifier les informations d'une pièce (référence, nom, prix, seuil).
    // Le stock physique n'est PAS modifiable ici : il change uniquement via les mouvements.
    public PieceResponse updatePiece(Long id, PieceRequest request) {

        Piece piece = pieceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pièce introuvable"));

        if (pieceRepository.existsByReferenceAndIdNot(
                request.getReference(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Cette référence existe déjà");
        }

        pieceMapper.updateEntityFromRequest(request, piece);

        Piece updatedPiece = pieceRepository.save(piece);

        return pieceMapper.toResponse(updatedPiece);
    }

    // Supprimer une pièce
    public void deletePiece(Long id) {

        Piece piece = pieceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pièce introuvable"));

        boolean hasMovements = mouvementRepository.existsByPieceId(id);
        boolean hasReservations = reservationRepository.existsByPieceId(id);

        if (hasMovements || hasReservations) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer une pièce avec un historique");
        }

        pieceRepository.delete(piece);
    }

    // Récupérer les pièces en stock faible
    @Transactional(readOnly = true)
    public List<PieceResponse> getPiecesEnStockFaible() {

        return pieceRepository.findPiecesEnStockFaible()
                .stream()
                .map(pieceMapper::toResponse)
                .toList();
    }
}
