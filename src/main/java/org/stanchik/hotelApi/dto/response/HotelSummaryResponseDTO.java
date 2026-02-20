package org.stanchik.hotelApi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Summary response object for hotel (used in lists)", title = "Hotel Summary Response", type = "object", required = true)
public record HotelSummaryResponseDTO (

        @Schema(description = "Hotel ID", title = "ID", type = "integer", required = true, example = "1")
        Long id,

        @Schema(description = "Name of the hotel", title = "Name", type = "string", required = true, example = "DoubleTree by Hilton Minsk")
        String name,

        @Schema(description = "Description of the hotel", title = "Description", type = "string", required = false, example = "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...")
        String description,

        @Schema(description = "Full formatted address", title = "Address", type = "string", required = true, example = "9 Pobediteley Avenue, Minsk, 220004, Belarus")
        String address,

        @Schema(description = "Hotel phone number", title = "Phone", type = "string", required = false, example = "+375 17 309-80-00")
        String phone
) {}
