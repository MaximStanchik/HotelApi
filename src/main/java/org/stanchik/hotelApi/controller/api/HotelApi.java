package org.stanchik.hotelApi.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.stanchik.hotelApi.dto.request.AmenitiesRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelSearchRequestDTO;
import org.stanchik.hotelApi.dto.response.ErrorResponseDTO;
import org.stanchik.hotelApi.dto.response.HistogramResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;

import java.util.List;

@Tag(name = "Hotels", description = "REST API for working with hotels")
public interface HotelApi {

    @Operation(summary = "Get all hotels", description = "Retrieve all hotels with summary information")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hotels retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HotelSummaryResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<List<HotelSummaryResponseDTO>> getAllHotels();

    @Operation(summary = "Get hotel by ID", description = "Retrieve detailed information for a specific hotel")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hotel retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HotelDetailResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Hotel not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<HotelDetailResponseDTO> getHotelById(
            @Parameter(description = "Hotel ID", required = true, example = "1") Long id);

    @Operation(summary = "Search hotels", description = "Search hotels by name, brand, city, country, amenities")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hotels retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HotelSummaryResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid search parameters",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<List<HotelSummaryResponseDTO>> searchHotels(@Valid HotelSearchRequestDTO request);

    @Operation(summary = "Create hotel", description = "Create a new hotel")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Hotel created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HotelSummaryResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<HotelSummaryResponseDTO> createHotel(
            @RequestBody(description = "Hotel data", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HotelCreateRequestDTO.class)))
            @Valid @NotNull HotelCreateRequestDTO request);

    @Operation(summary = "Add amenities", description = "Add amenities list to an existing hotel")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Amenities added successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HotelSummaryResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid amenities",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Hotel not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<HotelSummaryResponseDTO> addAmenities(
            @Parameter(description = "Hotel ID", required = true, example = "1") Long id,
            @RequestBody(description = "Amenities request", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AmenitiesRequestDTO.class)))
            @Valid @NotNull AmenitiesRequestDTO request);

    @Operation(summary = "Get histogram", description = "Get number of hotels grouped by brand, city, country, amenities")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Histogram retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HistogramResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Unsupported histogram param",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<HistogramResponseDTO> getHotelHistogram(
            @Parameter(description = "Histogram param", required = true, example = "city") String param);
}
