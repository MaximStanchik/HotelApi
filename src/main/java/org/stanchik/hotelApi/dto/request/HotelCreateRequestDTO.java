package org.stanchik.hotelApi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Request object for creating a new hotel", title = "Hotel Create Request", type = "object", required = true)
public record HotelCreateRequestDTO (

        @NotBlank(message = "{validation.hotel.name.required}")
        @Size(min = 2, max = 100, message = "{validation.hotel.name.size}")
        @Schema(description = "Name of the hotel", title = "Hotel Name", type = "string", required = true, example = "DoubleTree by Hilton Minsk")
        String name,

        @Size(max = 2000, message = "{validation.hotel.description.size}")
        @Schema(description = "Description of the hotel", title = "Description", type = "string", required = false, example = "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...")
        String description,

        @NotBlank(message = "{validation.hotel.brand.required}")
        @Size(max = 100, message = "{validation.hotel.brand.size}")
        @Schema(description = "Hotel brand/chain", title = "Brand", type = "string", required = true, example = "Hilton")
        String brand,

        @Valid
        @NotNull(message = "{validation.hotel.address.required}")
        @Schema(description = "Hotel address information", title = "Address", type = "object", required = true)
        AddressRequestDTO address,

        @Valid
        @NotEmpty(message = "{validation.hotel.contacts.required}")
        @Schema(description = "Hotel contacts list", title = "Contacts", type = "array", required = true)
        List<@Valid ContactsRequestDTO> contacts,

        @Valid
        @NotNull(message = "{validation.hotel.arrivalTime.required}")
        @Schema(description = "Hotel check-in/check-out times", title = "Arrival Time", type = "object", required = true)
        ArrivalTimeRequestDTO arrivalTime
) {}
