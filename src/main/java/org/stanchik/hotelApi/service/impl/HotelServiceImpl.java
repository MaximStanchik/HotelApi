package org.stanchik.hotelApi.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.stanchik.hotelApi.constant.hotel.HotelLogMessage;
import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.request.AmenitiesRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelSearchRequestDTO;
import org.stanchik.hotelApi.dto.response.HistogramResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;
import org.stanchik.hotelApi.entity.Hotel;
import org.stanchik.hotelApi.exception.ResourceNotFoundException;
import org.stanchik.hotelApi.mapper.HotelMapper;
import org.stanchik.hotelApi.repository.HotelRepository;
import org.stanchik.hotelApi.repository.HotelSpecifications;
import org.stanchik.hotelApi.service.HotelService;
import org.stanchik.hotelApi.util.MessageUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;
    private final MessageUtil messageUtil;

    @Override
    @Transactional(readOnly = true)
    public List<HotelSummaryResponseDTO> getAllHotels() {
        log.info(messageUtil.get(HotelLogMessage.FETCH_ALL));
        return mapToSummaryList(hotelRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public HotelDetailResponseDTO getHotelById(Long id) {
        log.info(messageUtil.format(HotelLogMessage.FETCH_BY_ID, id));
        return hotelMapper.toDetailResponse(findHotelById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelSummaryResponseDTO> searchHotels(HotelSearchRequestDTO request) {
        String name = request.name();
        String brand = request.brand();
        String city = request.city();
        String country = request.country();
        String amenity = request.amenity();

        log.info(messageUtil.format(HotelLogMessage.SEARCH, name, brand, city, country, amenity));

        var spec = HotelSpecifications.nameContains(name)
                .and(HotelSpecifications.brandContains(brand))
                .and(HotelSpecifications.cityContains(city))
                .and(HotelSpecifications.countryContains(country))
                .and(HotelSpecifications.hasAmenity(amenity));

        return mapToSummaryList(hotelRepository.findAll(spec));
    }

    @Override
    public HotelSummaryResponseDTO createHotel(HotelCreateRequestDTO request) {
        log.info(messageUtil.get(HotelLogMessage.CREATE));
        Hotel hotel = hotelMapper.toEntity(request);
        Hotel saved = hotelRepository.save(hotel);
        log.info(messageUtil.format(HotelLogMessage.CREATED_SUCCESS, saved.getId()));
        return hotelMapper.toSummaryResponse(saved);
    }

    @Override
    public HotelSummaryResponseDTO addAmenities(Long id, AmenitiesRequestDTO request) {
        if (request == null) {
            log.info(messageUtil.format(HotelLogMessage.ADD_AMENITIES, id, 0));
            return hotelMapper.toSummaryResponse(findHotelById(id));
        }

        List<String> amenities = request.amenities();
        if (amenities == null) {
            log.info(messageUtil.format(HotelLogMessage.ADD_AMENITIES, id, 0));
            return hotelMapper.toSummaryResponse(findHotelById(id));
        }

        Set<String> uniqueRequested = new LinkedHashSet<>(amenities);
        log.info(messageUtil.format(HotelLogMessage.ADD_AMENITIES, id, uniqueRequested.size()));

        Hotel hotel = findHotelById(id);
        List<String> hotelAmenities = hotel.getAmenities();
        List<String> safeHotelAmenities = hotelAmenities != null ? hotelAmenities : new ArrayList<>();

        List<String> toAdd = uniqueRequested.stream()
                .filter(a -> !safeHotelAmenities.contains(a))
                .toList();

        if (toAdd.isEmpty()) {
            return hotelMapper.toSummaryResponse(hotel);
        }

        if (hotelAmenities == null) {
            hotel.setAmenities(new ArrayList<>(toAdd));
        } else {
            hotelAmenities.addAll(toAdd);
        }

        hotelRepository.save(hotel);
        return hotelMapper.toSummaryResponse(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public HistogramResponseDTO getHotelHistogram(String param) {
        log.info(messageUtil.format(HotelLogMessage.HISTOGRAM, param));

        List<Object[]> raw = switch (param.trim().toLowerCase()) {
            case "brand" -> hotelRepository.histogramByBrand();
            case "city" -> hotelRepository.histogramByCity();
            case "country" -> hotelRepository.histogramByCountry();
            case "amenities" -> hotelRepository.histogramByAmenities();
            default -> throw new IllegalArgumentException("Unsupported histogram param: " + param);
        };

        Map<String, Long> data = new LinkedHashMap<>();
        for (Object[] row : raw) {
            if (row != null && row.length >= 2 && row[0] != null && row[1] != null) {
                data.put(String.valueOf(row[0]), (Long) row[1]);
            }
        }

        return new HistogramResponseDTO(data);
    }

    private List<HotelSummaryResponseDTO> mapToSummaryList(List<Hotel> hotels) {
        return hotels.stream()
                .map(hotelMapper::toSummaryResponse)
                .toList();
    }

    private Hotel findHotelById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
    }
}