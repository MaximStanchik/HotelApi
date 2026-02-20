package org.stanchik.hotelApi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response object for hotel address", title = "Address Response", type = "object", required = true)
public record AddressResponseDTO(

        @Schema(description = "House number of the hotel", title = "House Number", type = "integer", required = true, example = "9")
        Integer houseNumber,

        @Schema(description = "Street name of the hotel", title = "Street", type = "string", required = true, example = "Pobediteley Avenue")
        String street,

        @Schema(description = "City where the hotel is located", title = "City", type = "string", required = true, example = "Minsk")
        String city,

        @Schema(description = "Country where the hotel is located", title = "Country", type = "string", required = true, example = "Belarus")
        String country,

        @Schema(description = "Post code of the hotel location", title = "Post Code", type = "string", required = true, example = "220004")
        String postCode
) {}