package org.stanchik.hotelApi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

import java.util.List;

@Schema(description = "Error response object", title = "Error Response", type = "object", required = true)
public record ErrorResponseDTO (

        @Schema(description = "Error message", title = "Message", type = "string", required = true, example = "Validation failed")
        String message,

        @Schema(description = "HTTP status code", title = "Status", type = "integer", required = true, example = "400")
        int status,

        @Schema(description = "List of errors", title = "Errors", type = "array", required = false)
        List<String> errors,

        @Schema(description = "Timestamp", title = "Timestamp", type = "string", required = true, example = "2025-01-15T10:30:00")
        LocalDateTime timestamp
) {}
