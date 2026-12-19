
package com.example.spare_parts_service.mapper;

import com.example.spare_parts_service.dto.mouvement.MouvementStockRequest;
import com.example.spare_parts_service.dto.mouvement.MouvementStockResponse;
import com.example.spare_parts_service.entity.MouvementStock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MouvementStockMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "piece", ignore = true)
    @Mapping(target = "dateMouvement", ignore = true)
    MouvementStock toEntity(MouvementStockRequest request);

    @Mapping(target = "pieceId", source = "piece.id")
    @Mapping(target = "pieceReference", source = "piece.reference")
    MouvementStockResponse toResponse(MouvementStock mouvement);
}
