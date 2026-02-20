package org.stanchik.hotelApi.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

@Schema(description = "Request object for hotel arrival time", title = "Arrival Time Request", type = "object", required = true)
public record ArrivalTimeRequestDTO(
        @NotNull(message = "{validation.arrivalTime.checkIn.required}")
        @Schema(description = "Check-in time for the hotel", title = "Check-In", type = "string", required = true, example = "14:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime checkIn,

        @Schema(description = "Check-out time for the hotel", title = "Check-Out", type = "string", required = false, example = "12:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime checkOut
) {
}
