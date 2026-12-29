package com.example.spare_parts_service.service;

import com.example.spare_parts_service.dto.reservation.ReservationRequest;
import com.example.spare_parts_service.dto.reservation.ReservationResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.entity.Reservation;
import com.example.spare_parts_service.enums.StatutReservation;
import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.kafka.SparePartEventProducer;
import com.example.spare_parts_service.mapper.ReservationMapper;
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
class ReservationServiceTest {

    @Mock ReservationRepository reservationRepository;
    @Mock PieceRepository pieceRepository;
    @Mock MouvementStockRepository mouvementRepository;
    @Mock SparePartEventProducer eventProducer;

    ReservationService service;
    Piece piece;

    @BeforeEach
    void setUp() {
        ReservationMapper mapper = Mappers.getMapper(ReservationMapper.class);
        service = new ReservationService(
                reservationRepository, pieceRepository, mouvementRepository, mapper, eventProducer);

        // stock 100, réservé 30 -> disponible 70
        piece = new Piece("REF-1", "Roulement", BigDecimal.TEN, 100, 20);
        piece.setId(1L);
        piece.setQuantiteReservee(30);
    }

    private ReservationRequest request(int quantite) {
        ReservationRequest r = new ReservationRequest();
        r.setPieceId(1L);
        r.setInterventionId(15L);
        r.setQuantite(quantite);
        return r;
    }

    private Reservation reservation(StatutReservation statut, int quantite) {
        Reservation r = new Reservation(piece, 15L, quantite);
        r.setId(5L);
        r.setStatut(statut);
        return r;
    }

    private ResponseStatusException assertStatus(HttpStatus attendu, Runnable action) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(attendu, HttpStatus.valueOf(ex.getStatusCode().value()));
        return ex;
    }

    @Test
    void creation_augmenteLeReserveSansToucherAuStockPhysique() {
        when(pieceRepository.findById(1L)).thenReturn(Optional.of(piece));
        when(reservationRepository.existsByPieceIdAndInterventionIdAndStatut(
                1L, 15L, StatutReservation.RESERVEE)).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(i -> i.getArgument(0));

        ReservationResponse response = service.createReservation(request(10));

        assertEquals(40, piece.getQuantiteReservee());
        assertEquals(100, piece.getQuantiteEnStock());
        assertEquals(StatutReservation.RESERVEE, response.getStatut());
    }

    @Test
    void creation_refuseSiStockDisponibleInsuffisant_409() {
        when(pieceRepository.findById(1L)).thenReturn(Optional.of(piece));

        ResponseStatusException ex =
                assertStatus(HttpStatus.CONFLICT, () -> service.createReservation(request(80)));

        assertTrue(ex.getReason().contains("insuffisant"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void creation_refuseSiReservationActiveExiste_409_avecMessageDistinct() {
        when(pieceRepository.findById(1L)).thenReturn(Optional.of(piece));
        when(reservationRepository.existsByPieceIdAndInterventionIdAndStatut(
                1L, 15L, StatutReservation.RESERVEE)).thenReturn(true);

        ResponseStatusException ex =
                assertStatus(HttpStatus.CONFLICT, () -> service.createReservation(request(5)));

        assertTrue(ex.getReason().contains("réservation active"));
    }

    @Test
    void creation_pieceInconnue_404() {
        when(pieceRepository.findById(1L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> service.createReservation(request(5)));
    }

    @Test
    void consommation_diminueStockEtReserve_etCreeUnMouvementSortie() {
        Reservation r = reservation(StatutReservation.RESERVEE, 30);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(i -> i.getArgument(0));

        ReservationResponse response = service.consumeReservation(5L);

        assertEquals(70, piece.getQuantiteEnStock());
        assertEquals(0, piece.getQuantiteReservee());
        assertEquals(StatutReservation.CONSOMMEE, response.getStatut());

        ArgumentCaptor<MouvementStock> captor = ArgumentCaptor.forClass(MouvementStock.class);
        verify(mouvementRepository).save(captor.capture());
        assertEquals(TypeMouvement.SORTIE, captor.getValue().getType());
        assertEquals(30, captor.getValue().getQuantite());
        assertEquals(15L, captor.getValue().getInterventionId());
    }

    @Test
    void consommation_deuxiemeFois_409() {
        Reservation r = reservation(StatutReservation.CONSOMMEE, 30);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));

        assertStatus(HttpStatus.CONFLICT, () -> service.consumeReservation(5L));
    }

    @Test
    void annulation_liberelReserveSansToucherAuStockPhysique() {
        Reservation r = reservation(StatutReservation.RESERVEE, 30);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(i -> i.getArgument(0));

        ReservationResponse response = service.cancelReservation(5L);

        assertEquals(0, piece.getQuantiteReservee());
        assertEquals(100, piece.getQuantiteEnStock());
        assertEquals(StatutReservation.ANNULEE, response.getStatut());
        verify(mouvementRepository, never()).save(any());
    }

    @Test
    void annulation_reservationDejaAnnulee_409() {
        Reservation r = reservation(StatutReservation.ANNULEE, 30);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));

        assertStatus(HttpStatus.CONFLICT, () -> service.cancelReservation(5L));
    }
}
