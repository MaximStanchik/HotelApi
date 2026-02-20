package org.stanchik.hotelApi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.stanchik.hotelApi.dto.request.AmenitiesRequestDTO;
import org.stanchik.hotelApi.dto.request.HotelCreateRequestDTO;
import org.stanchik.hotelApi.dto.response.HistogramResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelDetailResponseDTO;
import org.stanchik.hotelApi.dto.response.HotelSummaryResponseDTO;
import org.stanchik.hotelApi.exception.GlobalExceptionHandler;
import org.stanchik.hotelApi.exception.ResourceNotFoundException;
import org.stanchik.hotelApi.service.HotelService;
import org.stanchik.hotelApi.util.MessageUtil;
import org.stanchik.hotelApi.util.TestDataFactory;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = HotelController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
@DisplayName("HotelController: verifies request mapping, validation, and exception handling")
class HotelControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HotelService hotelService;

    @MockBean
    private MessageUtil messageUtil;

    @Nested
    @DisplayName("GET /property-view/hotels")
    class GetAllHotels {

        @Test
        @DisplayName("returns 200 and list of hotels")
        void shouldReturnOk() throws Exception {
            List<HotelSummaryResponseDTO> list = List.of(TestDataFactory.hotelSummary(1));
            when(hotelService.getAllHotels()).thenReturn(list);

            mockMvc.perform(get("/property-view/hotels"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(1));
        }
    }

    @Nested
    @DisplayName("GET /property-view/hotels/{id}")
    class GetHotelById {

        @Test
        @DisplayName("returns 200 and hotel")
        void shouldReturnOk() throws Exception {
            HotelDetailResponseDTO dto = TestDataFactory.hotelDetail(1);
            when(hotelService.getHotelById(1L)).thenReturn(dto);

            mockMvc.perform(get("/property-view/hotels/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.brand").value("Hilton"));
        }

        @Test
        @DisplayName("returns 404 with ErrorResponseDTO when hotel does not exist")
        void shouldReturnNotFound() throws Exception {
            when(hotelService.getHotelById(1L)).thenThrow(new ResourceNotFoundException("Hotel not found"));

            mockMvc.perform(get("/property-view/hotels/1"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Hotel not found"))
                    .andExpect(jsonPath("$.status").value(404));
        }

        @Test
        @DisplayName("returns 400 when id path variable is not a number")
        void shouldReturnBadRequestOnInvalidIdPathVariable() throws Exception {
            mockMvc.perform(get("/property-view/hotels/not-a-number"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Invalid request"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).getHotelById(any());
        }
    }

    @Nested
    @DisplayName("GET /property-view/search")
    class SearchHotels {

        @Test
        @DisplayName("returns 200 and list")
        void shouldReturnOk() throws Exception {
            List<HotelSummaryResponseDTO> list = List.of(TestDataFactory.hotelSummary(1));
            when(hotelService.searchHotels(any())).thenReturn(list);

            mockMvc.perform(get("/property-view/search")
                            .queryParam("city", "Minsk"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
        }

        @Test
        @DisplayName("returns 200 when no query params are provided")
        void shouldReturnOkWhenNoParams() throws Exception {
            List<HotelSummaryResponseDTO> list = List.of(TestDataFactory.hotelSummary(1));
            when(hotelService.searchHotels(any())).thenReturn(list);

            mockMvc.perform(get("/property-view/search"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
        }

        @Test
        @DisplayName("returns 400 on invalid query param")
        void shouldReturnBadRequestOnInvalidQueryParam() throws Exception {
            mockMvc.perform(get("/property-view/search")
                            .queryParam("amenity", "@@@"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.status").value(400));
        }
    }

    @Nested
    @DisplayName("POST /property-view/hotels")
    class CreateHotel {

        @Test
        @DisplayName("returns 201 and created hotel on valid request")
        void shouldReturnCreated() throws Exception {
            HotelSummaryResponseDTO dto = TestDataFactory.hotelSummary(10);
            when(hotelService.createHotel(any())).thenReturn(dto);

            HotelCreateRequestDTO bodyDto = TestDataFactory.hotelCreateRequest();
            String body = objectMapper.writeValueAsString(bodyDto);

            mockMvc.perform(post("/property-view/hotels")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(10));
        }

        @Test
        @DisplayName("returns 400 on validation errors")
        void shouldReturnBadRequestOnInvalidBody() throws Exception {
            String body = "{}";

            mockMvc.perform(post("/property-view/hotels")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).createHotel(any());
        }

        @Test
        @DisplayName("returns 400 when request body is missing")
        void shouldReturnBadRequestOnMissingBody() throws Exception {
            mockMvc.perform(post("/property-view/hotels")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or missing request body"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).createHotel(any());
        }

        @Test
        @DisplayName("returns 400 when request body is null JSON")
        void shouldReturnBadRequestOnNullJsonBody() throws Exception {
            mockMvc.perform(post("/property-view/hotels")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("null"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or missing request body"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).createHotel(any());
        }
     }

    @Nested
    @DisplayName("POST /property-view/hotels/{id}/amenities")
    class AddAmenities {

        @Test
        @DisplayName("returns 200 and hotel summary on success")
        void shouldReturnOkWithBody() throws Exception {
            when(hotelService.addAmenities(eq(1L), any(AmenitiesRequestDTO.class)))
                    .thenReturn(TestDataFactory.hotelSummary(1));

            AmenitiesRequestDTO bodyDto = TestDataFactory.amenitiesRequest();
            String body = objectMapper.writeValueAsString(bodyDto);

            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1));

            verify(hotelService).addAmenities(eq(1L), any(AmenitiesRequestDTO.class));
        }

        @Test
        @DisplayName("returns 200 on success even when amenities contain duplicates")
        void shouldReturnOkOnDuplicates() throws Exception {
            when(hotelService.addAmenities(eq(1L), any(AmenitiesRequestDTO.class)))
                    .thenReturn(TestDataFactory.hotelSummary(1));

            AmenitiesRequestDTO bodyDto = new AmenitiesRequestDTO(List.of("Free WiFi", "Free WiFi"));
            String body = objectMapper.writeValueAsString(bodyDto);

            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1));

            verify(hotelService).addAmenities(eq(1L), any(AmenitiesRequestDTO.class));
        }

        @Test
        @DisplayName("returns 400 when request body is missing")
        void shouldReturnBadRequestOnMissingBody() throws Exception {
            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or missing request body"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).addAmenities(any(), any());
        }

        @Test
        @DisplayName("returns 400 when request body is null JSON")
        void shouldReturnBadRequestOnNullJsonBody() throws Exception {
            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("null"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Malformed or missing request body"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).addAmenities(any(), any());
        }

        @Test
        @DisplayName("returns 400 when amenities field is missing")
        void shouldReturnBadRequestWhenAmenitiesMissing() throws Exception {
            String body = "{}";

            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).addAmenities(any(), any());
        }

        @Test
        @DisplayName("returns 400 when amenities is empty array")
        void shouldReturnBadRequestWhenAmenitiesEmpty() throws Exception {
            String body = objectMapper.writeValueAsString(new AmenitiesRequestDTO(List.of()));

            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).addAmenities(any(), any());
        }

        @Test
        @DisplayName("returns 400 when amenities is null")
        void shouldReturnBadRequestWhenAmenitiesNull() throws Exception {
            String body = "{\"amenities\":null}";

            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).addAmenities(any(), any());
        }

        @Test
        @DisplayName("returns 400 when amenities contains blank item")
        void shouldReturnBadRequestWhenAmenitiesContainsBlank() throws Exception {
            String body = objectMapper.writeValueAsString(new AmenitiesRequestDTO(List.of(" ")));

            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).addAmenities(any(), any());
        }

        @Test
        @DisplayName("returns 400 when path variable id is not a number")
        void shouldReturnBadRequestOnInvalidIdPathVariable() throws Exception {
            AmenitiesRequestDTO bodyDto = TestDataFactory.amenitiesRequest();
            String body = objectMapper.writeValueAsString(bodyDto);

            mockMvc.perform(post("/property-view/hotels/not-a-number/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Invalid request"))
                    .andExpect(jsonPath("$.status").value(400));

            verify(hotelService, never()).addAmenities(any(), any());
        }

        @Test
        @DisplayName("returns 400 on validation errors")
        void shouldReturnBadRequest() throws Exception {
            String body = "{}";

            mockMvc.perform(post("/property-view/hotels/1/amenities")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"));

            verify(hotelService, never()).addAmenities(any(), any());
        }
     }

    @Nested
    @DisplayName("GET /property-view/histogram/{param}")
    class Histogram {

        @Test
        @DisplayName("returns 200 and histogram dto")
        void shouldReturnOk() throws Exception {
            HistogramResponseDTO dto = TestDataFactory.histogramResponse();
            when(hotelService.getHotelHistogram("city")).thenReturn(dto);

            mockMvc.perform(get("/property-view/histogram/city"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.Minsk").value(1));
        }

        @Test
        @DisplayName("returns 400 on unsupported param")
        void shouldReturnBadRequestOnUnsupportedParam() throws Exception {
            doThrow(new IllegalArgumentException("Unsupported histogram param: bad"))
                    .when(hotelService).getHotelHistogram("bad");

            mockMvc.perform(get("/property-view/histogram/bad"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Invalid request"))
                    .andExpect(jsonPath("$.status").value(400));
        }
    }
}
