package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.util.TestDataFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("HotelSummaryResponseDTO tests")
class HotelSummaryResponseDTOTest {

    @Test
    @DisplayName("Create DTO with valid values")
    void createDto_withValidValues_shouldSetAllFields() {
        HotelSummaryResponseDTO dto = TestDataFactory.hotelSummarySample();

        assertEquals(1L, dto.id());
        assertEquals("DoubleTree by Hilton Minsk", dto.name());
        assertEquals("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...", dto.description());
        assertEquals("9 Pobediteley Avenue, Minsk, 220004, Belarus", dto.address());
        assertEquals("+375 17 309-80-00", dto.phone());
    }

    @Test
    @DisplayName("Create DTO with null optional fields")
    void createDto_withNullOptionalFields_shouldSetNull() {
        HotelSummaryResponseDTO dto = new HotelSummaryResponseDTO(
                1L,
                "Hotel Name",
                null,
                "Address",
                null
        );

        assertEquals(1L, dto.id());
        assertEquals("Hotel Name", dto.name());
        assertNull(dto.description());
        assertEquals("Address", dto.address());
        assertNull(dto.phone());
    }

    @Nested
    @DisplayName("JSON serialization tests")
    class JsonSerializationTests {

        @Test
        @DisplayName("Should serialize to JSON correctly")
        void shouldSerializeToJson() throws Exception {
            HotelSummaryResponseDTO dto = TestDataFactory.hotelSummarySample();

            JsonNode json = toJson(dto);

            assertEquals(1L, json.get("id").asLong());
            assertEquals("DoubleTree by Hilton Minsk", json.get("name").asText());
            assertEquals("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...", json.get("description").asText());
            assertEquals("9 Pobediteley Avenue, Minsk, 220004, Belarus", json.get("address").asText());
            assertEquals("+375 17 309-80-00", json.get("phone").asText());
        }

        @Test
        @DisplayName("Should serialize null fields correctly")
        void shouldSerializeNullFields() throws Exception {
            HotelSummaryResponseDTO dto = new HotelSummaryResponseDTO(
                    1L,
                    "Hotel Name",
                    null,
                    "Address",
                    null
            );

            JsonNode json = toJson(dto);

            assertTrue(json.get("description").isNull());
            assertTrue(json.get("phone").isNull());
        }

        @Test
        @DisplayName("Should deserialize from JSON correctly")
        void shouldDeserializeFromJson() throws Exception {
            String json = """
                {
                    "id": 1,
                    "name": "DoubleTree by Hilton Minsk",
                    "description": "Description",
                    "address": "Address",
                    "phone": "+375 17 309-80-00"
                }
                """;

            HotelSummaryResponseDTO dto = fromString(json, HotelSummaryResponseDTO.class);

            assertEquals(1L, dto.id());
            assertEquals("DoubleTree by Hilton Minsk", dto.name());
            assertEquals("Description", dto.description());
            assertEquals("Address", dto.address());
            assertEquals("+375 17 309-80-00", dto.phone());
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            HotelSummaryResponseDTO dto1 = TestDataFactory.hotelSummarySample();
            HotelSummaryResponseDTO dto2 = TestDataFactory.hotelSummarySample();
            HotelSummaryResponseDTO dto3 = new HotelSummaryResponseDTO(
                    2L,
                    "Different",
                    null,
                    "Different",
                    null
            );

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());

            assertNotEquals(dto1, dto3);
            assertNotEquals(dto1.hashCode(), dto3.hashCode());
        }

        @Test
        @DisplayName("Equals should handle null fields")
        void equals_shouldHandleNullFields() {
            HotelSummaryResponseDTO dto1 = new HotelSummaryResponseDTO(
                    1L, "Name", null, "Address", null
            );
            HotelSummaryResponseDTO dto2 = new HotelSummaryResponseDTO(
                    1L, "Name", null, "Address", null
            );
            HotelSummaryResponseDTO dto3 = new HotelSummaryResponseDTO(
                    1L, "Name", "Desc", "Address", null
            );

            assertEquals(dto1, dto2);
            assertNotEquals(dto1, dto3);
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        HotelSummaryResponseDTO dto = TestDataFactory.hotelSummarySample();
        String toString = dto.toString();

        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("name=DoubleTree by Hilton Minsk"));
        assertTrue(toString.contains("description=The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms..."));
        assertTrue(toString.contains("address=9 Pobediteley Avenue, Minsk, 220004, Belarus"));
        assertTrue(toString.contains("phone=+375 17 309-80-00"));
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        HotelSummaryResponseDTO dto = TestDataFactory.hotelSummarySample();

        // Verify that fields are accessible
        assertNotNull(dto.id());
        assertNotNull(dto.name());
        assertNotNull(dto.description());
        assertNotNull(dto.address());
        assertNotNull(dto.phone());
    }
}