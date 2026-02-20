package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Response object for histogram data", title = "Histogram Response", type = "object", required = true)
public record HistogramResponseDTO(
        @Schema(description = "Histogram data grouped by parameter", title = "Data", type = "object", required = true,
                example = "{\"Minsk\": 5, \"Moscow\": 3, \"Mogilev\": 2}")
        Map<String, Long> data
) {
        @JsonValue
        public Map<String, Long> getData() {
                return data;
        }
}
