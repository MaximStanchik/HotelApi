package org.stanchik.hotelApi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.stanchik.hotelApi.dto.request.AmenitiesRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelSearchRequestDTO;
import org.stanchik.hotelApi.dto.response.HistogramResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;
import org.stanchik.hotelApi.entity.Hotel;
import org.stanchik.hotelApi.exception.ResourceNotFoundException;
import org.stanchik.hotelApi.mapper.HotelMapper;
import org.stanchik.hotelApi.repository.HotelRepository;
import org.stanchik.hotelApi.service.impl.HotelServiceImpl;
import org.stanchik.hotelApi.util.MessageUtil;
import org.stanchik.hotelApi.util.TestDataFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("HotelServiceImpl: unit tests")
class HotelServiceImplTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private HotelMapper hotelMapper;

    @Mock
    private MessageUtil messageUtil;

    @InjectMocks
    private HotelServiceImpl hotelService;

    @Captor
    private ArgumentCaptor<Specification<Hotel>> specificationCaptor;

    @Captor
    private ArgumentCaptor<Hotel> hotelCaptor;

    private Hotel testHotel;
    private HotelSummaryResponseDTO testSummaryResponse;
    private HotelDetailResponseDTO testDetailResponse;
    private HotelCreateRequestDTO testCreateRequest;
    private AmenitiesRequestDTO testAmenitiesRequest;

    @BeforeEach
    void setUp() {
        testHotel = Hotel.builder()
                .id(1L)
                .name("Test Hotel")
                .brand("Test Brand")
                .description("Test Description")
                .amenities(new ArrayList<>(List.of("A", "B")))
                .build();

        testSummaryResponse = TestDataFactory.hotelSummary(1);
        testDetailResponse = TestDataFactory.hotelDetail(1);
        testCreateRequest = TestDataFactory.hotelCreateRequest();
        testAmenitiesRequest = new AmenitiesRequestDTO(List.of("C", "D"));

        lenient().when(messageUtil.get(anyString())).thenReturn("log message");
        lenient().when(messageUtil.format(anyString(), any())).thenReturn("formatted log message");
        lenient().when(messageUtil.format(anyString(), any(), any())).thenReturn("formatted log message");
        lenient().when(messageUtil.format(anyString(), any(), any(), any(), any(), any())).thenReturn("formatted log message");
    }

    private Hotel createHotelWithId(Long id) {
        return Hotel.builder()
                .id(id)
                .name("Hotel " + id)
                .brand("Brand " + id)
                .amenities(new ArrayList<>())
                .build();
    }

    @Nested
    @DisplayName("getAllHotels() method tests")
    class GetAllHotelsTests {

        @Test
        @DisplayName("should return list of hotel summaries")
        void shouldReturnListOfHotelSummaries() {
            List<Hotel> hotels = List.of(
                    createHotelWithId(1L),
                    createHotelWithId(2L)
            );

            when(hotelRepository.findAll()).thenReturn(hotels);
            when(hotelMapper.toSummaryResponse(any(Hotel.class)))
                    .thenAnswer(invocation -> {
                        Hotel hotel = invocation.getArgument(0);
                        return TestDataFactory.hotelSummary(hotel.getId());
                    });

            List<HotelSummaryResponseDTO> result = hotelService.getAllHotels();

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(2, result.size()),
                    () -> verify(hotelRepository).findAll(),
                    () -> verify(hotelMapper, times(2)).toSummaryResponse(any(Hotel.class))
            );
        }

        @Test
        @DisplayName("should return empty list when no hotels exist")
        void shouldReturnEmptyListWhenNoHotels() {
            when(hotelRepository.findAll()).thenReturn(List.<Hotel>of());

            List<HotelSummaryResponseDTO> result = hotelService.getAllHotels();

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertTrue(result.isEmpty())
            );
        }
    }

    @Nested
    @DisplayName("getHotelById() method tests")
    class GetHotelByIdTests {

        @Test
        @DisplayName("should return hotel detail when found")
        void shouldReturnHotelDetailWhenFound() {
            when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
            when(hotelMapper.toDetailResponse(testHotel)).thenReturn(testDetailResponse);

            HotelDetailResponseDTO result = hotelService.getHotelById(1L);

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(1L, result.id()),
                    () -> verify(hotelRepository).findById(1L),
                    () -> verify(hotelMapper).toDetailResponse(testHotel)
            );
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when hotel not found")
        void shouldThrowNotFoundExceptionWhenHotelNotFound() {
            when(hotelRepository.findById(999L)).thenReturn(Optional.empty());

            assertAll(
                    () -> assertThrows(ResourceNotFoundException.class,
                            () -> hotelService.getHotelById(999L)),
                    () -> verify(hotelRepository).findById(999L),
                    () -> verifyNoInteractions(hotelMapper)
            );
        }
    }

    @Nested
    @DisplayName("searchHotels() method tests")
    class SearchHotelsTests {

        @Test
        @DisplayName("should search with all parameters")
        void shouldSearchWithAllParameters() {
            HotelSearchRequestDTO request = new HotelSearchRequestDTO(
                    "Hilton", "Hilton", "Minsk", "Belarus", "WiFi"
            );
            List<Hotel> hotels = List.of(testHotel);

            when(hotelRepository.findAll(any(Specification.class))).thenReturn(hotels);
            when(hotelMapper.toSummaryResponse(testHotel)).thenReturn(testSummaryResponse);

            List<HotelSummaryResponseDTO> result = hotelService.searchHotels(request);

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(1, result.size()),
                    () -> verify(hotelRepository).findAll(any(Specification.class))
            );
        }

        @Test
        @DisplayName("should search with null parameters")
        void shouldSearchWithNullParameters() {
            HotelSearchRequestDTO request = new HotelSearchRequestDTO(null, null, null, null, null);
            List<Hotel> hotels = List.of(testHotel);

            when(hotelRepository.findAll(any(Specification.class))).thenReturn(hotels);
            when(hotelMapper.toSummaryResponse(testHotel)).thenReturn(testSummaryResponse);

            List<HotelSummaryResponseDTO> result = hotelService.searchHotels(request);

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(1, result.size()),
                    () -> verify(hotelRepository).findAll(any(Specification.class))
            );
        }

        @Test
        @DisplayName("should return empty list when no hotels match")
        void shouldReturnEmptyListWhenNoMatch() {
            HotelSearchRequestDTO request = new HotelSearchRequestDTO(
                    "NonExistent", null, null, null, null
            );

            when(hotelRepository.findAll(any(Specification.class))).thenReturn(List.<Hotel>of());

            List<HotelSummaryResponseDTO> result = hotelService.searchHotels(request);

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertTrue(result.isEmpty())
            );
        }
    }

    @Nested
    @DisplayName("createHotel() method tests")
    class CreateHotelTests {

        @Test
        @DisplayName("should create and return new hotel")
        void shouldCreateAndReturnNewHotel() {
            Hotel unsavedHotel = Hotel.builder().name("New Hotel").build();
            Hotel savedHotel = Hotel.builder().id(1L).name("New Hotel").build();

            when(hotelMapper.toEntity(testCreateRequest)).thenReturn(unsavedHotel);
            when(hotelRepository.save(unsavedHotel)).thenReturn(savedHotel);
            when(hotelMapper.toSummaryResponse(savedHotel)).thenReturn(testSummaryResponse);

            HotelSummaryResponseDTO result = hotelService.createHotel(testCreateRequest);

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(1L, result.id()),
                    () -> verify(hotelMapper).toEntity(testCreateRequest),
                    () -> verify(hotelRepository).save(unsavedHotel),
                    () -> verify(hotelMapper).toSummaryResponse(savedHotel)
            );
        }

        @Test
        @DisplayName("should set empty amenities list")
        void shouldSetEmptyAmenitiesList() {
            Hotel unsavedHotel = Hotel.builder().build();

            when(hotelMapper.toEntity(testCreateRequest)).thenReturn(unsavedHotel);
            when(hotelRepository.save(unsavedHotel)).thenReturn(unsavedHotel);
            when(hotelMapper.toSummaryResponse(unsavedHotel)).thenReturn(testSummaryResponse);

            hotelService.createHotel(testCreateRequest);

            assertNotNull(unsavedHotel.getAmenities());
            assertTrue(unsavedHotel.getAmenities().isEmpty());
        }
    }

    @Nested
    @DisplayName("addAmenities() method tests")
    class AddAmenitiesTests {

        @Test
        @DisplayName("should add new amenities to existing list")
        void shouldAddNewAmenitiesToExistingList() {
            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .amenities(new ArrayList<>(List.of("A", "B")))
                    .build();

            when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));

            hotelService.addAmenities(1L, new AmenitiesRequestDTO(List.of("C", "D")));

            assertAll(
                    () -> assertEquals(List.of("A", "B", "C", "D"), hotel.getAmenities()),
                    () -> verify(hotelRepository).save(hotel)
            );
        }

        @Test
        @DisplayName("should initialize amenities list when null")
        void shouldInitializeAmenitiesListWhenNull() {
            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .amenities(null)
                    .build();

            when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));

            hotelService.addAmenities(1L, new AmenitiesRequestDTO(List.of("A", "B")));

            assertAll(
                    () -> assertEquals(List.of("A", "B"), hotel.getAmenities()),
                    () -> verify(hotelRepository).save(hotel)
            );
        }

        @Test
        @DisplayName("should not add duplicate amenities")
        void shouldNotAddDuplicateAmenities() {
            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .amenities(new ArrayList<>(List.of("A", "B")))
                    .build();

            when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));

            hotelService.addAmenities(1L, new AmenitiesRequestDTO(List.of("A", "B", "C")));

            assertAll(
                    () -> assertEquals(List.of("A", "B", "C"), hotel.getAmenities()),
                    () -> verify(hotelRepository).save(hotel)
            );
        }

        @Test
        @DisplayName("should handle request with duplicate amenities")
        void shouldHandleRequestWithDuplicateAmenities() {
            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .amenities(new ArrayList<>(List.of("A")))
                    .build();

            when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));

            hotelService.addAmenities(1L, new AmenitiesRequestDTO(List.of("B", "B", "B")));

            assertAll(
                    () -> assertEquals(List.of("A", "B"), hotel.getAmenities()),
                    () -> verify(hotelRepository).save(hotel)
            );
        }

        @Test
        @DisplayName("should not save when no new amenities added")
        void shouldNotSaveWhenNoNewAmenities() {
            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .amenities(new ArrayList<>(List.of("A", "B")))
                    .build();

            when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));

            hotelService.addAmenities(1L, new AmenitiesRequestDTO(List.of("A", "B")));

            verify(hotelRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when hotel not found")
        void shouldThrowNotFoundExceptionWhenHotelNotFound() {
            when(hotelRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> hotelService.addAmenities(999L, testAmenitiesRequest));
        }
    }

    @Nested
    @DisplayName("getHotelHistogram() method tests")
    class GetHotelHistogramTests {

        @Test
        @DisplayName("should return brand histogram")
        void shouldReturnBrandHistogram() {
            List<Object[]> rawData = Arrays.asList(
                    new Object[]{"Hilton", 5L},
                    new Object[]{"Marriott", 3L},
                    new Object[]{"Hyatt", 2L}
            );

            when(hotelRepository.histogramByBrand()).thenReturn(rawData);

            HistogramResponseDTO result = hotelService.getHotelHistogram("brand");

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(3, result.data().size()),
                    () -> assertEquals(5L, result.data().get("Hilton")),
                    () -> assertEquals(3L, result.data().get("Marriott")),
                    () -> assertEquals(2L, result.data().get("Hyatt"))
            );
        }

        @Test
        @DisplayName("should return city histogram")
        void shouldReturnCityHistogram() {
            List<Object[]> rawData = Arrays.asList(
                    new Object[]{"Minsk", 5L},
                    new Object[]{"Moscow", 3L},
                    new Object[]{"Kiev", 2L}
            );

            when(hotelRepository.histogramByCity()).thenReturn(rawData);

            HistogramResponseDTO result = hotelService.getHotelHistogram("city");

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(3, result.data().size()),
                    () -> assertEquals(5L, result.data().get("Minsk")),
                    () -> assertEquals(3L, result.data().get("Moscow")),
                    () -> assertEquals(2L, result.data().get("Kiev"))
            );
        }

        @Test
        @DisplayName("should return country histogram")
        void shouldReturnCountryHistogram() {
            List<Object[]> rawData = Arrays.asList(
                    new Object[]{"Belarus", 5L},
                    new Object[]{"Russia", 3L},
                    new Object[]{"Ukraine", 2L}
            );

            when(hotelRepository.histogramByCountry()).thenReturn(rawData);

            HistogramResponseDTO result = hotelService.getHotelHistogram("country");

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(3, result.data().size()),
                    () -> assertEquals(5L, result.data().get("Belarus")),
                    () -> assertEquals(3L, result.data().get("Russia")),
                    () -> assertEquals(2L, result.data().get("Ukraine"))
            );
        }

        @Test
        @DisplayName("should return amenities histogram")
        void shouldReturnAmenitiesHistogram() {
            List<Object[]> rawData = Arrays.asList(
                    new Object[]{"Free WiFi", 20L},
                    new Object[]{"Parking", 15L},
                    new Object[]{"Pool", 5L}
            );

            when(hotelRepository.histogramByAmenities()).thenReturn(rawData);

            HistogramResponseDTO result = hotelService.getHotelHistogram("amenities");

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(3, result.data().size()),
                    () -> assertEquals(20L, result.data().get("Free WiFi")),
                    () -> assertEquals(15L, result.data().get("Parking")),
                    () -> assertEquals(5L, result.data().get("Pool"))
            );
        }

        @Test
        @DisplayName("should filter out invalid rows")
        void shouldFilterOutInvalidRows() {
            List<Object[]> rawData = Arrays.asList(
                    null,
                    new Object[]{"Valid", 5L},
                    new Object[]{"Invalid"},
                    new Object[]{null, 3L},
                    new Object[]{"Invalid2", null},
                    new Object[]{"Valid2", 2L}
            );

            when(hotelRepository.histogramByBrand()).thenReturn(rawData);

            HistogramResponseDTO result = hotelService.getHotelHistogram("brand");

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertEquals(2, result.data().size()),
                    () -> assertEquals(5L, result.data().get("Valid")),
                    () -> assertEquals(2L, result.data().get("Valid2"))
            );
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for unsupported parameter")
        void shouldThrowExceptionForUnsupportedParam() {
    assertThrows(IllegalArgumentException.class,
            () -> hotelService.getHotelHistogram("unsupported"));
        }

        @Test
        @DisplayName("should handle empty result")
        void shouldHandleEmptyResult() {
            when(hotelRepository.histogramByBrand()).thenReturn(List.<Object[]>of());

            HistogramResponseDTO result = hotelService.getHotelHistogram("brand");

            assertAll(
                    () -> assertNotNull(result),
                    () -> assertTrue(result.data().isEmpty())
            );
        }
    }
}