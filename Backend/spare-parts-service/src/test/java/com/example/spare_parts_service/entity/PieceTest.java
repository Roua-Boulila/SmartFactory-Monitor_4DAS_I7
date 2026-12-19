package com.example.spare_parts_service.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PieceTest {

    private Piece piece(int stock, int reserve, int seuil) {
        Piece p = new Piece("REF", "Nom", BigDecimal.ONE, stock, seuil);
        p.setQuantiteReservee(reserve);
        return p;
    }

    @Test
    void quantiteDisponible_estStockMoinsReserve() {
        assertEquals(70, piece(100, 30, 20).getQuantiteDisponible());
    }

    @Test
    void estEnStockFaible_compareLeDisponibleAuSeuil() {
        assertTrue(piece(100, 85, 20).estEnStockFaible());   // disponible 15 <= 20
        assertTrue(piece(100, 80, 20).estEnStockFaible());   // disponible 20 <= 20
        assertFalse(piece(100, 30, 20).estEnStockFaible());  // disponible 70 > 20
    }
}
