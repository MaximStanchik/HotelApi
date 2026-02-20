package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

@Schema(description = "Response object for hotel arrival time", title = "Arrival Time Response", type = "object", required = true)
public record ArrivalTimeResponseDTO (

        @Schema(description = "Check-in time for the hotel", title = "Check-In", type = "string", required = true, example = "14:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime checkIn,

        @Schema(description = "Check-out time for the hotel", title = "Check-Out", type = "string", required = false, example = "12:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime checkOut
) {}
