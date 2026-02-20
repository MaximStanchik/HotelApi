package org.stanchik.hotelApi.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.stanchik.hotelApi.dto.request.ArrivalTimeRequestDTO;
import org.stanchik.hotelApi.dto.response.ArrivalTimeResponseDTO;
import org.stanchik.hotelApi.entity.ArrivalTime;

@Mapper(componentModel = "spring")
public interface ArrivalTimeMapper {

    @Mapping(target = "id", ignore = true)
    ArrivalTime toEntity(ArrivalTimeRequestDTO dto);

    ArrivalTimeResponseDTO toResponse(ArrivalTime entity);
}
