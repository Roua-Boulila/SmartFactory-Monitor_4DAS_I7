
package com.example.spare_parts_service.mapper;

import com.example.spare_parts_service.dto.reservation.ReservationRequest;
import com.example.spare_parts_service.dto.reservation.ReservationResponse;
import com.example.spare_parts_service.entity.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    // Request vers Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "piece", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "dateReservation", ignore = true)
    Reservation toEntity(ReservationRequest request);

    // Entity vers Response
    @Mapping(target = "pieceId", source = "piece.id")
    @Mapping(target = "pieceReference", source = "piece.reference")
    @Mapping(target = "pieceNom", source = "piece.nom")
    ReservationResponse toResponse(Reservation reservation);
}
