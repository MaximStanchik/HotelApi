package org.stanchik.hotelApi.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.stanchik.hotelApi.dto.request.AddressRequestDTO;
import org.stanchik.hotelApi.dto.response.AddressResponseDTO;
import org.stanchik.hotelApi.entity.Address;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    @Mapping(target = "id", ignore = true)
    Address toEntity(AddressRequestDTO dto);

    AddressResponseDTO toResponse(Address entity);
}
