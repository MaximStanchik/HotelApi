package org.stanchik.hotelApi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Search parameters for filtering hotels", title = "Hotel Search Request", type = "object", required = false)
public record HotelSearchRequestDTO(
        @Size(max = 100, message = "{validation.hotel.search.name.size}")
        @Pattern(regexp = "^[a-zA-Z0-9\\s-]*$", message = "Only letters, numbers, spaces and hyphens allowed")
        @Schema(description = "Filter by hotel name", title = "Hotel Name", type = "string", required = false, example = "Hilton")
        String name,

        @Size(max = 100, message = "{validation.hotel.search.brand.size}")
        @Schema(description = "Filter by hotel brand", title = "Brand", type = "string", required = false, example = "Hilton")
        String brand,

        @Size(max = 100, message = "{validation.hotel.search.city.size}")
        @Schema(description = "Filter by city", title = "City", type = "string", required = false, example = "Minsk")
        String city,

        @Size(max = 100, message = "{validation.hotel.search.country.size}")
        @Schema(description = "Filter by country", title = "Country", type = "string", required = false, example = "Belarus")
        String country,

        @Size(max = 255, message = "{validation.hotel.search.amenity.size}")
        @Pattern(regexp = "^[\\p{L}\\p{N}\\s\\-']*$", message = "{validation.hotel.search.amenity.pattern}")
        @Schema(description = "Filter by amenity", title = "Amenity", type = "string", required = false, example = "Free WiFi")
        String amenity
) {
}
