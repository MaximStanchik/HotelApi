package org.stanchik.hotelApi.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.AfterMapping;
import org.mapstruct.MappingTarget;
import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;
import org.stanchik.hotelApi.entity.Address;
import org.stanchik.hotelApi.entity.Contacts;
import org.stanchik.hotelApi.entity.Hotel;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.util.Comparator;
import java.util.List;

@Mapper(componentModel = "spring", uses = {AddressMapper.class, ContactsMapper.class, ArrivalTimeMapper.class})
public interface HotelMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "amenities", ignore = true)
    Hotel toEntity(HotelCreateRequestDTO dto);

    HotelDetailResponseDTO toDetailResponse(Hotel entity);

    @Mapping(target = "address", source = "address", qualifiedByName = "formatAddress")
    @Mapping(target = "phone", source = "contacts", qualifiedByName = "extractPhone")
    HotelSummaryResponseDTO toSummaryResponse(Hotel entity);

    @AfterMapping
    default void setContactsBackReference(@MappingTarget Hotel hotel) {
        if (hotel.getContacts() == null) {
            return;
        }
        for (Contacts contact : hotel.getContacts()) {
            if (contact == null) {
                continue;
            }
            contact.setHotel(hotel);
            if (contact.getDisplayOrder() == null) {
                contact.setDisplayOrder(0);
            }
        }
    }

    @Named("formatAddress")
    static String formatAddress(Address address) {
        if (address == null) {
            return null;
        }
        String houseNumber = address.getHouseNumber() == null ? "" : String.valueOf(address.getHouseNumber());
        String street = address.getStreet() == null ? "" : address.getStreet();
        String city = address.getCity() == null ? "" : address.getCity();
        String postCode = address.getPostCode() == null ? "" : address.getPostCode();
        String country = address.getCountry() == null ? "" : address.getCountry();

        String firstLine = (houseNumber + " " + street).trim();

        StringBuilder sb = new StringBuilder();
        if (!firstLine.isBlank()) {
            sb.append(firstLine);
        }
        if (!city.isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(city);
        }
        if (!postCode.isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(postCode);
        }
        if (!country.isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(country);
        }

        String result = sb.toString().trim();
        return result.isBlank() ? null : result;
    }

    @Named("extractPhone")
    static String extractPhone(List<Contacts> contacts) {
        if (contacts == null || contacts.isEmpty()) {
            return null;
        }
        return contacts.stream()
                .filter(c -> c != null && c.getContactType() == ContactMethodTypeEnum.PHONE && c.getContactValue() != null)
                .min(Comparator.comparing(c -> c.getDisplayOrder() == null ? 0 : c.getDisplayOrder()))
                .map(Contacts::getContactValue)
                .orElse(null);
    }
}
