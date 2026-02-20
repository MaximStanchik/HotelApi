package org.stanchik.hotelApi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Request object for creating/updating a hotel address", title = "Address Request", type = "object", required = true)
public record AddressRequestDTO (
        @NotNull(message = "{validation.address.houseNumber.required}")
        @Min(value = 1, message = "{validation.address.houseNumber.min}")
        @Schema(description = "House number of the hotel", title = "House Number", type = "integer", required = true, example = "9")
        Integer houseNumber,

        @NotBlank(message = "{validation.address.street.required}")
        @Size(max = 255, message = "{validation.address.street.size}")
        @Schema(description = "Street name of the hotel", title = "Street", type = "string", required = true, example = "Pobediteley Avenue")
        String street,

        @NotBlank(message = "{validation.address.city.required}")
        @Size(max = 100, message = "{validation.address.city.size}")
        @Schema(description = "City where the hotel is located", title = "City", type = "string", required = true, example = "Minsk")
        String city,

        @NotBlank(message = "{validation.address.country.required}")
        @Size(max = 100, message = "{validation.address.country.size}")
        @Schema(description = "Country where the hotel is located", title = "Country", type = "string", required = true, example = "Belarus")
        String country,

        @NotBlank(message = "{validation.address.postCode.required}")
        @Pattern(regexp = "^\\d{6}$", message = "{validation.address.postCode.pattern}")
        @Schema(description = "Post code of the hotel location", title = "Post Code", type = "string", required = true, example = "220004")
        String postCode
) {}
