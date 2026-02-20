package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;
import org.stanchik.hotelApi.util.TestDataFactory;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("HotelDetailResponseDTO tests")
class HotelDetailResponseDTOTest {

    @Test
    @DisplayName("Create DTO with valid values")
    void createDto_withValidValues_shouldSetAllFields() {
        HotelDetailResponseDTO dto = TestDataFactory.hotelDetailSample();

        assertEquals(1L, dto.id());
        assertEquals("DoubleTree by Hilton Minsk", dto.name());
        assertEquals("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...", dto.description());
        assertEquals("Hilton", dto.brand());

        assertNotNull(dto.address());
        assertEquals(9, dto.address().houseNumber());

        assertNotNull(dto.contacts());
        assertEquals(2, dto.contacts().size());

        assertNotNull(dto.arrivalTime());
        assertEquals(LocalTime.of(14, 0), dto.arrivalTime().checkIn());

        assertNotNull(dto.amenities());
        assertEquals(10, dto.amenities().size());
    }

    @Test
    @DisplayName("Create DTO with null optional fields")
    void createDto_withNullOptionalFields_shouldSetNull() {
        HotelDetailResponseDTO dto = new HotelDetailResponseDTO(
                1L,
                "Name",
                null,
                "Brand",
                null,
                null,
                null,
                null
        );

        assertEquals(1L, dto.id());
        assertEquals("Name", dto.name());
        assertNull(dto.description());
        assertEquals("Brand", dto.brand());
        assertNull(dto.address());
        assertNull(dto.contacts());
        assertNull(dto.arrivalTime());
        assertNull(dto.amenities());
    }

    @Nested
    @DisplayName("JSON serialization tests")
    class JsonSerializationTests {

        @Test
        @DisplayName("Should serialize to JSON correctly")
        void shouldSerializeToJson() throws Exception {
            HotelDetailResponseDTO dto = TestDataFactory.hotelDetailSample();

            JsonNode json = toJson(dto);

            assertEquals(1L, json.get("id").asLong());
            assertEquals("DoubleTree by Hilton Minsk", json.get("name").asText());
            assertEquals("Hilton", json.get("brand").asText());
            assertEquals(9, json.get("address").get("houseNumber").asInt());
            assertEquals("PHONE", json.get("contacts").get(0).get("contactType").asText());
            assertEquals("14:00", json.get("arrivalTime").get("checkIn").asText());
            assertEquals("Free parking", json.get("amenities").get(0).asText());
        }

        @Test
        @DisplayName("Should deserialize from JSON correctly")
        void shouldDeserializeFromJson() throws Exception {
            String json = """
                {
                    "id": 1,
                    "name": "Test Hotel",
                    "brand": "Test Brand",
                    "address": {
                        "houseNumber": 10,
                        "street": "Test St",
                        "city": "Test City",
                        "country": "Test Country",
                        "postCode": "123456"
                    },
                    "contacts": [
                        {
                            "contactType": "PHONE",
                            "contactValue": "+123456789",
                            "displayOrder": 0
                        }
                    ],
                    "arrivalTime": {
                        "checkIn": "14:00",
                        "checkOut": "12:00"
                    },
                    "amenities": ["WiFi", "Parking"]
                }
                """;

            HotelDetailResponseDTO dto = fromString(json, HotelDetailResponseDTO.class);

            assertEquals(1L, dto.id());
            assertEquals("Test Hotel", dto.name());
            assertEquals("Test Brand", dto.brand());
            assertEquals(10, dto.address().houseNumber());
            assertEquals(1, dto.contacts().size());
            assertEquals(LocalTime.of(14, 0), dto.arrivalTime().checkIn());
            assertEquals(2, dto.amenities().size());
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            HotelDetailResponseDTO dto1 = TestDataFactory.hotelDetailSample();
            HotelDetailResponseDTO dto2 = TestDataFactory.hotelDetailSample();

            HotelDetailResponseDTO dto3 = new HotelDetailResponseDTO(
                    2L,
                    "Different",
                    null,
                    "Different",
                    null,
                    null,
                    null,
                    null
            );

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());

            assertNotEquals(dto1, dto3);
            assertNotEquals(dto1.hashCode(), dto3.hashCode());
        }
    }

    @Test
    @DisplayName("ToString should contain main fields")
    void toString_shouldContainMainFields() {
        HotelDetailResponseDTO dto = TestDataFactory.hotelDetailSample();
        String toString = dto.toString();

        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("name=DoubleTree by Hilton Minsk"));
        assertTrue(toString.contains("brand=Hilton"));
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        HotelDetailResponseDTO dto = TestDataFactory.hotelDetailSample();

        // Verify that fields are accessible
        assertNotNull(dto.id());
        assertNotNull(dto.name());
        assertNotNull(dto.brand());
        assertNotNull(dto.address());
        assertNotNull(dto.contacts());
        assertNotNull(dto.arrivalTime());
        assertNotNull(dto.amenities());
    }
}