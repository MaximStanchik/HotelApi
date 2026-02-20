package org.stanchik.hotelApi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(description = "Request object for adding amenities to a hotel", title = "Amenities Request", type = "object", required = true)
public record AmenitiesRequestDTO (

        @NotEmpty(message = "{validation.amenities.list.notEmpty}")
        @Schema(description = "List of amenities to add to the hotel", title = "Amenities", type = "array", required = true,
                example = "[\"Free parking\", \"Free WiFi\", \"Non-smoking rooms\"]")
        List<@NotBlank(message = "{validation.amenities.item.notBlank}") @Size(max = 255) String> amenities
) {}
