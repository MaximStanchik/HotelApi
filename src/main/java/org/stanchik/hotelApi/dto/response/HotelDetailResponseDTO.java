package org.stanchik.hotelApi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Detailed response object for hotel (used for single hotel view)", title = "Hotel Detail Response", type = "object", required = true)
public record HotelDetailResponseDTO (

        @Schema(description = "Hotel ID", title = "ID", type = "integer", required = true, example = "1")
        Long id,

        @Schema(description = "Name of the hotel", title = "Name", type = "string", required = true, example = "DoubleTree by Hilton Minsk")
        String name,

        @Schema(description = "Description of the hotel", title = "Description", type = "string", required = false, example = "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...")
        String description,

        @Schema(description = "Hotel brand/chain", title = "Brand", type = "string", required = true, example = "Hilton")
        String brand,

        @Schema(description = "Hotel address information", title = "Address", type = "object", required = true)
        AddressResponseDTO address,

        @Schema(description = "Hotel contacts list", title = "Contacts", type = "array", required = true)
        List<ContactsResponseDTO> contacts,

        @Schema(description = "Hotel check-in/check-out times", title = "Arrival Time", type = "object", required = true)
        ArrivalTimeResponseDTO arrivalTime,

        @Schema(description = "List of amenities available at the hotel", title = "Amenities", type = "array", required = true,
                example = "[\"Free parking\", \"Free WiFi\", \"Non-smoking rooms\"]")
        List<String> amenities
) {}
