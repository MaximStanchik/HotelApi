package org.stanchik.hotelApi.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.stanchik.hotelApi.controller.api.HotelApi;

import org.stanchik.hotelApi.dto.request.AmenitiesRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelSearchRequestDTO;
import org.stanchik.hotelApi.dto.response.HistogramResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;
import org.stanchik.hotelApi.service.HotelService;

import java.util.List;

@RestController
@Validated
@RequestMapping("/property-view")
@RequiredArgsConstructor
public class HotelController implements HotelApi {

    private final HotelService hotelService;

    @GetMapping("/hotels")
    @Override
    public ResponseEntity<List<HotelSummaryResponseDTO>> getAllHotels() {
        return ResponseEntity.ok(hotelService.getAllHotels());
    }

    @GetMapping("/hotels/{id}")
    @Override
    public ResponseEntity<HotelDetailResponseDTO> getHotelById(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.getHotelById(id));
    }

    @GetMapping("/search")
    @Override
    public ResponseEntity<List<HotelSummaryResponseDTO>> searchHotels(@Valid @ModelAttribute HotelSearchRequestDTO request) {
        return ResponseEntity.ok(hotelService.searchHotels(request));
    }

    @PostMapping("/hotels")
    @Override
    public ResponseEntity<HotelSummaryResponseDTO> createHotel(@Valid @NotNull @RequestBody HotelCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hotelService.createHotel(request));
    }

    @PostMapping("/hotels/{id}/amenities")
    @Override
    public ResponseEntity<HotelSummaryResponseDTO> addAmenities(
            @PathVariable Long id,
            @Valid @NotNull @RequestBody AmenitiesRequestDTO request
    ) {
        return ResponseEntity.ok(hotelService.addAmenities(id, request));
    }

    @GetMapping("/histogram/{param}")
    @Override
    public ResponseEntity<HistogramResponseDTO> getHotelHistogram(@PathVariable String param) {
        return ResponseEntity.ok(hotelService.getHotelHistogram(param));
    }
}