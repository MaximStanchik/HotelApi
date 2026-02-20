package org.stanchik.hotelApi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

@Schema(description = "Response object for a single hotel contact (used inside contacts list)", title = "Contact Response", type = "object", required = true)
public record ContactsResponseDTO (
        @Schema(description = "Contact type", title = "Contact Type", type = "string", required = true, example = "PHONE")
        ContactMethodTypeEnum contactType,

        @Schema(description = "Contact value", title = "Contact Value", type = "string", required = true, example = "+375 17 309-80-00")
        String contactValue,

        @Schema(description = "Display order for contact sorting", title = "Display Order", type = "integer", required = true, example = "0")
        Integer displayOrder
) {}
