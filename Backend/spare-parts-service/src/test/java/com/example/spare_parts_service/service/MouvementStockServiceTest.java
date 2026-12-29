package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.mouvement.MouvementStockRequest;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.enums.SensAjustement;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.kafka.SparePartEventProducer;
import com.example.spare_parts_service.mapper.MouvementStockMapper;
import com.example.spare_parts_service.repository.MouvementStockRepository;
import com.example.spare_parts_service.repository.PieceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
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
class MouvementStockServiceTest {

    @Mock MouvementStockRepository mouvementRepository;
    @Mock PieceRepository pieceRepository;
    @Mock SparePartEventProducer eventProducer;

    MouvementStockService service;
    Piece piece;

    @BeforeEach
    void setUp() {
        MouvementStockMapper mapper = Mappers.getMapper(MouvementStockMapper.class);
        service = new MouvementStockService(mouvementRepository, pieceRepository, mapper, eventProducer);

        // stock 100, réservé 30 -> disponible 70
        piece = new Piece("REF-1", "Roulement", BigDecimal.TEN, 100, 20);
        piece.setId(1L);
        piece.setQuantiteReservee(30);

        lenient().when(pieceRepository.findById(1L)).thenReturn(Optional.of(piece));
        lenient().when(mouvementRepository.save(any(MouvementStock.class)))
                .thenAnswer(i -> i.getArgument(0));
    }

    private MouvementStockRequest request(TypeMouvement type, int quantite, SensAjustement sens) {
        MouvementStockRequest r = new MouvementStockRequest();
        r.setPieceId(1L);
        r.setType(type);
        r.setQuantite(quantite);
        r.setSensAjustement(sens);
        return r;
    }

    private void assertStatus(HttpStatus attendu, MouvementStockRequest request) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.createMouvement(request));
        assertEquals(attendu, HttpStatus.valueOf(ex.getStatusCode().value()));
    }

    @Test
    void entree_augmenteLeStock() {
        service.createMouvement(request(TypeMouvement.ENTREE, 50, null));
        assertEquals(150, piece.getQuantiteEnStock());
    }

    @Test
    void sortieManuelle_deQuatreVingtsAvecDisponibleSoixanteDix_409() {
        assertStatus(HttpStatus.CONFLICT, request(TypeMouvement.SORTIE, 80, null));
        assertEquals(100, piece.getQuantiteEnStock());
        verify(mouvementRepository, never()).save(any());
    }

    @Test
    void sortieManuelle_dansLeDisponible_diminueLeStock() {
        service.createMouvement(request(TypeMouvement.SORTIE, 70, null));
        assertEquals(30, piece.getQuantiteEnStock());
    }

    @Test
    void ajustementDiminution_sousLeReserve_409() {
        // 100 - 80 = 20 < réservé (30)
        assertStatus(HttpStatus.CONFLICT,
                request(TypeMouvement.AJUSTEMENT, 80, SensAjustement.DIMINUTION));
    }

    @Test
    void ajustementAugmentation_augmenteLeStock() {
        service.createMouvement(
                request(TypeMouvement.AJUSTEMENT, 10, SensAjustement.AUGMENTATION));
        assertEquals(110, piece.getQuantiteEnStock());
    }

    @Test
    void ajustementSansSens_400() {
        assertStatus(HttpStatus.BAD_REQUEST, request(TypeMouvement.AJUSTEMENT, 10, null));
    }

    @Test
    void sensSurUneEntree_400() {
        assertStatus(HttpStatus.BAD_REQUEST,
                request(TypeMouvement.ENTREE, 10, SensAjustement.AUGMENTATION));
    }

    @Test
    void pieceInconnue_404() {
        MouvementStockRequest r = request(TypeMouvement.ENTREE, 10, null);
        r.setPieceId(99L);
        when(pieceRepository.findById(99L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, r);
    }
}
