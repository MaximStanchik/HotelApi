package org.stanchik.hotelApi.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.stanchik.hotelApi.dto.request.ContactsRequestDTO;
import org.stanchik.hotelApi.dto.response.ContactsResponseDTO;
import org.stanchik.hotelApi.entity.Contacts;

@Mapper(componentModel = "spring")
public interface ContactsMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "displayOrder", defaultValue = "0")
    Contacts toEntity(ContactsRequestDTO dto);

    ContactsResponseDTO toResponse(Contacts entity);
}
