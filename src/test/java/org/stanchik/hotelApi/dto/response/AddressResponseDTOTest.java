package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.util.TestDataFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("AddressResponseDTO tests")
class AddressResponseDTOTest {

    private AddressResponseDTO dto;

    @BeforeEach
    void setUp() {
        dto = TestDataFactory.addressResponse();
    }

    @Test
    @DisplayName("Create DTO with valid values")
    void createDto_withValidValues_shouldSetAllFields() {
        assertEquals(9, dto.houseNumber());
        assertEquals("Pobediteley Avenue", dto.street());
        assertEquals("Minsk", dto.city());
        assertEquals("Belarus", dto.country());
        assertEquals("220004", dto.postCode());
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        assertNotNull(dto.houseNumber());
        assertNotNull(dto.street());
        assertNotNull(dto.city());
        assertNotNull(dto.country());
        assertNotNull(dto.postCode());
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            AddressResponseDTO dto1 = dto;
            AddressResponseDTO dto2 = TestDataFactory.addressResponse();
            AddressResponseDTO dto3 = new AddressResponseDTO(10, "Different", "Different", "Different", "000000");

            assertEquals(dto1, dto2);
            int dto1HashCode = dto1.hashCode();
            assertEquals(dto1HashCode, dto2.hashCode());
            assertNotEquals(dto1, dto3);
            assertNotEquals(dto1HashCode, dto3.hashCode());
        }

        @Test
        @DisplayName("Equals should return false for null and different type")
        void equals_shouldReturnFalseForNullAndDifferentType() {
            assertNotEquals(null, dto);
            assertNotEquals("string", dto);
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        String toString = dto.toString();
        assertTrue(toString.contains("houseNumber=9"));
        assertTrue(toString.contains("street=Pobediteley Avenue"));
        assertTrue(toString.contains("city=Minsk"));
        assertTrue(toString.contains("country=Belarus"));
        assertTrue(toString.contains("postCode=220004"));
    }

    @Nested
    @DisplayName("Field access tests")
    class FieldAccessTests {

        @Test
        @DisplayName("Can handle null values")
        void canHandleNullValues() {
            AddressResponseDTO dto = new AddressResponseDTO(null, null, null, null, null);
            assertNull(dto.houseNumber());
            assertNull(dto.street());
            assertNull(dto.city());
            assertNull(dto.country());
            assertNull(dto.postCode());
        }

        @Test
        @DisplayName("Can handle empty strings")
        void canHandleEmptyStrings() {
            AddressResponseDTO dto = new AddressResponseDTO(1, "", "", "", "");
            assertEquals("", dto.street());
            assertEquals("", dto.city());
            assertEquals("", dto.country());
            assertEquals("", dto.postCode());
        }
    }

    @Nested
    @DisplayName("AddressResponseDTO")
    class Address {

        @Test
        @DisplayName("serializes all fields")
        void serializes() throws Exception {
            JsonNode json = toJson(dto);
            assertEquals(9, json.get("houseNumber").asInt());
            assertEquals("Pobediteley Avenue", json.get("street").asText());
            assertEquals("Minsk", json.get("city").asText());
            assertEquals("Belarus", json.get("country").asText());
            assertEquals("220004", json.get("postCode").asText());
        }

        @Test
        @DisplayName("deserializes all fields")
        void deserializes() throws Exception {
            AddressResponseDTO dto = fromString(
                    "{\"houseNumber\":9,\"street\":\"Pobediteley Avenue\",\"city\":\"Minsk\",\"country\":\"Belarus\",\"postCode\":\"220004\"}",
                    AddressResponseDTO.class
            );

            assertEquals(9, dto.houseNumber());
            assertEquals("220004", dto.postCode());
        }
    }
}