package org.stanchik.hotelApi.service;

import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.request.AmenitiesRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelSearchRequestDTO;
import org.stanchik.hotelApi.dto.response.HistogramResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;

import java.util.List;
public interface HotelService {

    List<HotelSummaryResponseDTO> getAllHotels();

    HotelDetailResponseDTO getHotelById(Long id);

    List<HotelSummaryResponseDTO> searchHotels(HotelSearchRequestDTO request);

    HotelSummaryResponseDTO createHotel(HotelCreateRequestDTO request);

    HotelSummaryResponseDTO addAmenities(Long id, AmenitiesRequestDTO request);

    HistogramResponseDTO getHotelHistogram(String param);
}
