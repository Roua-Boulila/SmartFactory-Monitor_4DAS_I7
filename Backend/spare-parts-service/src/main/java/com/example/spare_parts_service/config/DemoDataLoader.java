package com.example.spare_parts_service.config;

import com.example.spare_parts_service.dto.piece.PieceRequest;
import com.example.spare_parts_service.dto.piece.PieceResponse;
import com.example.spare_parts_service.dto.reservation.ReservationRequest;
import com.example.spare_parts_service.repository.PieceRepository;
import com.example.spare_parts_service.service.PieceService;
import com.example.spare_parts_service.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Insère quelques pièces de démonstration au démarrage, uniquement si la table piece est vide.
 * Désactivable avec app.demo-data.enabled=false.
 */
@Component
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DemoDataLoader.class);

    private final PieceRepository pieceRepository;
    private final PieceService pieceService;
    private final ReservationService reservationService;

    public DemoDataLoader(PieceRepository pieceRepository,
                          PieceService pieceService,
                          ReservationService reservationService) {
        this.pieceRepository = pieceRepository;
        this.pieceService = pieceService;
        this.reservationService = reservationService;
    }

    @Override
    public void run(String... args) {

        if (pieceRepository.count() > 0) {
            return;
        }

        PieceResponse roulement = creer("ROUL-6204", "Roulement 6204", "12.50", 100, 20);
        creer("COUR-V12", "Courroie trapézoïdale V12", "8.90", 40, 10);
        creer("FILT-HUI-F3", "Filtre à huile F3", "15.00", 25, 10);
        creer("JOINT-HYD-45", "Joint hydraulique 45 mm", "4.20", 8, 10);   // stock faible

        // 30 roulements réservés pour l'intervention 15 : disponible = 70
        ReservationRequest reservation = new ReservationRequest();
        reservation.setPieceId(roulement.getId());
        reservation.setInterventionId(15L);
        reservation.setQuantite(30);
        reservationService.createReservation(reservation);

        logger.info("Données de démonstration insérées (4 pièces, 1 réservation)");
    }

    private PieceResponse creer(String reference, String nom, String prix, int stock, int seuil) {
        PieceRequest request = new PieceRequest();
        request.setReference(reference);
        request.setNom(nom);
        request.setPrixUnitaire(new BigDecimal(prix));
        request.setQuantiteEnStock(stock);
        request.setSeuilMinimum(seuil);
        return pieceService.createPiece(request);
    }
}
