package org.stanchik.hotelApi.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.stanchik.hotelApi.dto.request.AddressRequestDTO;
import org.stanchik.hotelApi.dto.request.AmenitiesRequestDTO;
import org.stanchik.hotelApi.dto.request.ArrivalTimeRequestDTO;
import org.stanchik.hotelApi.dto.request.ContactsRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelSearchRequestDTO;
import org.stanchik.hotelApi.dto.response.ErrorResponseDTO;
import org.stanchik.hotelApi.dto.response.HistogramResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;
import org.stanchik.hotelApi.dto.response.ContactsResponseDTO;
import org.stanchik.hotelApi.dto.response.AddressResponseDTO;
import org.stanchik.hotelApi.dto.response.ArrivalTimeResponseDTO;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TestDataFactory {

    public static AddressResponseDTO addressResponse() {
        return new AddressResponseDTO(9, "Pobediteley Avenue", "Minsk", "Belarus", "220004");
    }

    public static ArrivalTimeResponseDTO arrivalTimeResponse() {
        return new ArrivalTimeResponseDTO(LocalTime.of(14, 0), LocalTime.of(12, 0));
    }

    public static ContactsResponseDTO phoneContactResponse() {
        return new ContactsResponseDTO(ContactMethodTypeEnum.PHONE, "+375 17 309-80-00", 0);
    }

    public static ContactsResponseDTO emailContactResponse() {
        return new ContactsResponseDTO(ContactMethodTypeEnum.EMAIL, "doubletreeminsk.info@hilton.com", 1);
    }

    public static ErrorResponseDTO errorResponse() {
        return new ErrorResponseDTO(
                "Validation failed",
                400,
                List.of("Field error 1", "Field error 2"),
                LocalDateTime.of(2025, 1, 15, 10, 30, 0)
        );
    }

    public static HotelSummaryResponseDTO hotelSummary(long id) {
        return new HotelSummaryResponseDTO(
                id,
                "Hotel " + id,
                "Desc " + id,
                "Street 1, Minsk, 220000, Belarus",
                "+375 29 000-00-0" + id
        );
    }

    public static HotelSummaryResponseDTO hotelSummarySample() {
        return new HotelSummaryResponseDTO(
                1L,
                "DoubleTree by Hilton Minsk",
                "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...",
                "9 Pobediteley Avenue, Minsk, 220004, Belarus",
                "+375 17 309-80-00"
        );
    }

    public static HotelDetailResponseDTO hotelDetail(long id) {
        AddressResponseDTO address = addressResponse();

        List<ContactsResponseDTO> contacts = List.of(
                phoneContactResponse(),
                emailContactResponse()
        );

        ArrivalTimeResponseDTO arrival = arrivalTimeResponse();

        return new HotelDetailResponseDTO(
                id,
                "DoubleTree by Hilton Minsk",
                "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...",
                "Hilton",
                address,
                contacts,
                arrival,
                List.of(
                        "Free parking",
                        "Free WiFi",
                        "Non-smoking rooms",
                        "Concierge",
                        "On-site restaurant",
                        "Fitness center",
                        "Pet-friendly rooms",
                        "Room service",
                        "Business center",
                        "Meeting rooms"
                )
        );
    }

    public static HotelDetailResponseDTO hotelDetailSample() {
        return hotelDetail(1L);
    }

    public static HotelCreateRequestDTO hotelCreateRequest() {
        AddressRequestDTO address = addressRequest();
        List<ContactsRequestDTO> contacts = contactsRequestDefault();
        ArrivalTimeRequestDTO arrival = arrivalTimeRequest();

        return new HotelCreateRequestDTO(
                "DoubleTree by Hilton Minsk",
                "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...",
                "Hilton",
                address,
                contacts,
                arrival
        );
    }

    public static AddressRequestDTO addressRequest() {
        return new AddressRequestDTO(9, "Pobediteley Avenue", "Minsk", "Belarus", "220004");
    }

    public static List<ContactsRequestDTO> contactsRequestDefault() {
        return List.of(
                new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+375 17 309-80-00", 0),
                new ContactsRequestDTO(ContactMethodTypeEnum.EMAIL, "doubletreeminsk.info@hilton.com", 1)
        );
    }

    public static ArrivalTimeRequestDTO arrivalTimeRequest() {
        return new ArrivalTimeRequestDTO(LocalTime.of(14, 0), LocalTime.of(12, 0));
    }

    public static AmenitiesRequestDTO amenitiesRequest() {
        return new AmenitiesRequestDTO(List.of("Free parking", "Free WiFi"));
    }

    public static HistogramResponseDTO histogramResponse() {
        return new HistogramResponseDTO(Map.of("Minsk", 1L));
    }

    public static HistogramResponseDTO histogramResponseSample() {
        Map<String, Long> data = new LinkedHashMap<>();
        data.put("Minsk", 5L);
        data.put("Moscow", 3L);
        data.put("Mogilev", 2L);
        return new HistogramResponseDTO(data);
    }

    public static HotelSearchRequestDTO searchRequest() {
        return new HotelSearchRequestDTO("Hilton", "Hilton", "Minsk", "Belarus", "Free WiFi");
    }
}
