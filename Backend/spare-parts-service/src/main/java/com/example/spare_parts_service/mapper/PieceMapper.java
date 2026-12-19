package com.example.spare_parts_service.mapper;

import com.example.spare_parts_service.dto.piece.PieceRequest;
import com.example.spare_parts_service.dto.piece.PieceResponse;
import com.example.spare_parts_service.entity.Piece;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PieceMapper {

    // Request -> Entity (création). La quantité réservée démarre toujours à 0.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "quantiteReservee", ignore = true)
    Piece toEntity(PieceRequest request);

    // Entity -> Response
    @Mapping(target = "quantiteDisponible",
            expression = "java(piece.getQuantiteDisponible())")
    @Mapping(target = "stockFaible",
            expression = "java(piece.estEnStockFaible())")
    PieceResponse toResponse(Piece piece);

    // Mise à jour d'une pièce existante.
    // Le stock n'est jamais modifié ici : seuls les mouvements (et les réservations) le changent.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "quantiteReservee", ignore = true)
    @Mapping(target = "quantiteEnStock", ignore = true)
    void updateEntityFromRequest(
            PieceRequest request,
            @MappingTarget Piece piece
    );
}
