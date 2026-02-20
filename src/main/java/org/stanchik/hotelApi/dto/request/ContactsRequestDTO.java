package org.stanchik.hotelApi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

@Schema(description = "Request object for a single hotel contact (used inside contacts list)", title = "Contact Request", type = "object", required = true)
public record ContactsRequestDTO(
        @NotNull(message = "{validation.contacts.type.required}")
        @Schema(description = "Contact type", title = "Contact Type", type = "string", required = true, example = "PHONE")
        ContactMethodTypeEnum contactType,

        @NotBlank(message = "{validation.contacts.value.required}")
        @Size(max = 255, message = "{validation.contacts.value.size}")
        @Schema(description = "Contact value", title = "Contact Value", type = "string", required = true, example = "+375 17 309-80-00")
        String contactValue,

        @Schema(description = "Display order for contact sorting", title = "Display Order", type = "integer", required = false, example = "0")
        Integer displayOrder
) {
}
