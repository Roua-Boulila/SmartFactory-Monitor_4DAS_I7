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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PieceServiceTest {

    @Mock PieceRepository pieceRepository;
    @Mock MouvementStockRepository mouvementRepository;
    @Mock ReservationRepository reservationRepository;
    @Mock SparePartEventProducer eventProducer;

    PieceService service;

    @BeforeEach
    void setUp() {
        PieceMapper mapper = Mappers.getMapper(PieceMapper.class);
        service = new PieceService(
                pieceRepository, mapper, mouvementRepository, reservationRepository, eventProducer);
    }

    private PieceRequest request(String reference, int stock) {
        PieceRequest r = new PieceRequest();
        r.setReference(reference);
        r.setNom("Roulement");
        r.setPrixUnitaire(BigDecimal.TEN);
        r.setQuantiteEnStock(stock);
        r.setSeuilMinimum(20);
        return r;
    }

    @Test
    void creation_avecStockInitial_creeUnMouvementEntree() {
        when(pieceRepository.existsByReference("REF-1")).thenReturn(false);
        when(pieceRepository.save(any(Piece.class))).thenAnswer(i -> i.getArgument(0));

        PieceResponse response = service.createPiece(request("REF-1", 50));

        assertEquals(50, response.getQuantiteEnStock());
        assertEquals(0, response.getQuantiteReservee());

        ArgumentCaptor<MouvementStock> captor = ArgumentCaptor.forClass(MouvementStock.class);
        verify(mouvementRepository).save(captor.capture());
        assertEquals(TypeMouvement.ENTREE, captor.getValue().getType());
        assertEquals(50, captor.getValue().getQuantite());
        assertEquals("Stock initial", captor.getValue().getMotif());
    }

    @Test
    void creation_sansStockInitial_neCreePasDeMouvement() {
        when(pieceRepository.existsByReference("REF-2")).thenReturn(false);
        when(pieceRepository.save(any(Piece.class))).thenAnswer(i -> i.getArgument(0));

        service.createPiece(request("REF-2", 0));

        verify(mouvementRepository, never()).save(any());
    }

    @Test
    void creation_referenceDejaUtilisee_409() {
        when(pieceRepository.existsByReference("REF-1")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.createPiece(request("REF-1", 10)));

        assertEquals(HttpStatus.CONFLICT.value(), ex.getStatusCode().value());
        verify(pieceRepository, never()).save(any());
    }

    @Test
    void modification_neChangePasLeStock() {
        Piece existante = new Piece("REF-1", "Ancien nom", BigDecimal.ONE, 100, 10);
        existante.setId(1L);
        existante.setQuantiteReservee(30);
        when(pieceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(pieceRepository.existsByReferenceAndIdNot("REF-1", 1L)).thenReturn(false);
        when(pieceRepository.save(any(Piece.class))).thenAnswer(i -> i.getArgument(0));

        // la requête contient un stock différent : il doit être ignoré
        PieceResponse response = service.updatePiece(1L, request("REF-1", 5));

        assertEquals("Roulement", response.getNom());
        assertEquals(100, response.getQuantiteEnStock());
        assertEquals(30, response.getQuantiteReservee());
    }

    @Test
    void suppression_pieceAvecHistorique_409() {
        Piece existante = new Piece("REF-1", "Nom", BigDecimal.ONE, 10, 5);
        when(pieceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(mouvementRepository.existsByPieceId(1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.deletePiece(1L));

        assertEquals(HttpStatus.CONFLICT.value(), ex.getStatusCode().value());
        verify(pieceRepository, never()).delete(any());
    }
}
