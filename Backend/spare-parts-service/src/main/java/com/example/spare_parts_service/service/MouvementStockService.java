
package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.mouvement.MouvementStockRequest;
import com.example.spare_parts_service.dto.mouvement.MouvementStockResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.enums.SensAjustement;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.mapper.MouvementStockMapper;
import com.example.spare_parts_service.repository.MouvementStockRepository;
import com.example.spare_parts_service.repository.PieceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class MouvementStockService {

    private final MouvementStockRepository mouvementRepository;
    private final PieceRepository pieceRepository;
    private final MouvementStockMapper mouvementMapper;

    public MouvementStockService(
            MouvementStockRepository mouvementRepository,
            PieceRepository pieceRepository,
            MouvementStockMapper mouvementMapper) {

        this.mouvementRepository = mouvementRepository;
        this.pieceRepository = pieceRepository;
        this.mouvementMapper = mouvementMapper;
    }

    // Récupérer tous les mouvements
    @Transactional(readOnly = true)
    public List<MouvementStockResponse> getAllMouvements() {

        return mouvementRepository.findAll()
                .stream()
                .map(mouvementMapper::toResponse)
                .toList();
    }

    // Récupérer un mouvement par son ID
    @Transactional(readOnly = true)
    public MouvementStockResponse getMouvementById(Long id) {

        MouvementStock mouvement = mouvementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mouvement introuvable"));

        return mouvementMapper.toResponse(mouvement);
    }

    // Enregistrer un mouvement de stock
    public MouvementStockResponse createMouvement(
            MouvementStockRequest request) {

        // Vérifier l'existence de la pièce
        Piece piece = pieceRepository.findById(request.getPieceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pièce introuvable"));

        // Vérifier le type et le sens du mouvement
        verifierSensAjustement(request);

        // Appliquer le mouvement au stock
        appliquerMouvement(piece, request);

        // Créer l'entité MouvementStock
        MouvementStock mouvement = mouvementMapper.toEntity(request);
        mouvement.setPiece(piece);

        // Enregistrer le mouvement
        MouvementStock savedMouvement =
                mouvementRepository.save(mouvement);

        return mouvementMapper.toResponse(savedMouvement);
    }

    // Vérifier la cohérence du sens d'ajustement
    private void verifierSensAjustement(MouvementStockRequest request) {

        if (request.getType() == TypeMouvement.AJUSTEMENT
                && request.getSensAjustement() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le sens est obligatoire pour un ajustement");
        }

        if (request.getType() != TypeMouvement.AJUSTEMENT
                && request.getSensAjustement() != null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le sens est autorisé uniquement pour un ajustement");
        }
    }

    // Appliquer les règles métier sur le stock
    private void appliquerMouvement(
            Piece piece,
            MouvementStockRequest request) {

        int quantite = request.getQuantite();

        switch (request.getType()) {

            case ENTREE:
                piece.setQuantiteEnStock(
                        piece.getQuantiteEnStock() + quantite);
                break;

            case SORTIE:
                if (quantite > piece.getQuantiteDisponible()) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Stock disponible insuffisant");
                }

                piece.setQuantiteEnStock(
                        piece.getQuantiteEnStock() - quantite);
                break;

            case AJUSTEMENT:

                if (request.getSensAjustement()
                        == SensAjustement.AUGMENTATION) {

                    piece.setQuantiteEnStock(
                            piece.getQuantiteEnStock() + quantite);

                } else if (request.getSensAjustement()
                        == SensAjustement.DIMINUTION) {

                    int nouveauStock =
                            piece.getQuantiteEnStock() - quantite;

                    if (nouveauStock < piece.getQuantiteReservee()) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Impossible de diminuer le stock sous la quantité réservée");
                    }

                    piece.setQuantiteEnStock(nouveauStock);
                }
                break;
        }

        // Sauvegarder la nouvelle quantité
        pieceRepository.save(piece);
    }
}
