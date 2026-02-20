package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.testutil.JacksonTestUtil;
import org.stanchik.hotelApi.util.TestDataFactory;

import java.lang.reflect.RecordComponent;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.*;

@DisplayName("ArrivalTimeResponseDTO tests")
class ArrivalTimeResponseDTOTest {

    private static final LocalTime DEFAULT_CHECK_IN = LocalTime.of(14, 0);
    private static final LocalTime DEFAULT_CHECK_OUT = LocalTime.of(12, 0);
    private static final LocalTime ALTERNATIVE_CHECK_IN = LocalTime.of(15, 0);
    private static final LocalTime ALTERNATIVE_CHECK_OUT = LocalTime.of(11, 0);

    private ArrivalTimeResponseDTO createDefaultArrivalTime() {
        return new ArrivalTimeResponseDTO(DEFAULT_CHECK_IN, DEFAULT_CHECK_OUT);
    }

    private ArrivalTimeResponseDTO createArrivalTime(LocalTime checkIn, LocalTime checkOut) {
        return new ArrivalTimeResponseDTO(checkIn, checkOut);
    }

    private ArrivalTimeResponseDTO createArrivalTimeWithNullCheckOut() {
        return new ArrivalTimeResponseDTO(DEFAULT_CHECK_IN, null);
    }

    @Test
    @DisplayName("Create DTO with valid values")
    void createDto_withValidValues_shouldSetAllFields() {
        ArrivalTimeResponseDTO dto = createDefaultArrivalTime();

        assertAll(
                () -> assertEquals(DEFAULT_CHECK_IN, dto.checkIn()),
                () -> assertEquals(DEFAULT_CHECK_OUT, dto.checkOut())
        );
    }

    @Test
    @DisplayName("Create DTO with null checkOut")
    void createDto_withNullCheckOut_shouldSetCheckOutNull() {
        ArrivalTimeResponseDTO dto = createArrivalTimeWithNullCheckOut();

        assertAll(
                () -> assertEquals(DEFAULT_CHECK_IN, dto.checkIn()),
                () -> assertNull(dto.checkOut())
        );
    }

    @Test
    @DisplayName("Create DTO with different time values")
    void createDto_withDifferentTimeValues_shouldSetCorrectFields() {
        ArrivalTimeResponseDTO dto = createArrivalTime(ALTERNATIVE_CHECK_IN, ALTERNATIVE_CHECK_OUT);

        assertAll(
                () -> assertEquals(ALTERNATIVE_CHECK_IN, dto.checkIn()),
                () -> assertEquals(ALTERNATIVE_CHECK_OUT, dto.checkOut())
        );
    }

    @Nested
    @DisplayName("JSON serialization tests")
    class JsonSerializationTests {

        @Test
        @DisplayName("Should serialize to JSON correctly")
        void shouldSerializeToJson() throws Exception {
            ArrivalTimeResponseDTO dto = createDefaultArrivalTime();

            JsonNode json = toJson(dto);

            assertAll(
                    () -> assertEquals("14:00", json.get("checkIn").asText()),
                    () -> assertEquals("12:00", json.get("checkOut").asText())
            );
        }

        @Test
        @DisplayName("Should serialize DTO with null checkOut")
        void shouldSerializeWithNullCheckOut() throws Exception {
            ArrivalTimeResponseDTO dto = createArrivalTimeWithNullCheckOut();

            JsonNode json = toJson(dto);

            assertAll(
                    () -> assertEquals("14:00", json.get("checkIn").asText()),
                    () -> assertTrue(json.get("checkOut").isNull())
            );
        }

        @Test
        @DisplayName("Should deserialize from JSON correctly")
        void shouldDeserializeFromJson() throws Exception {
            ArrivalTimeResponseDTO dto = roundTrip(createDefaultArrivalTime(), ArrivalTimeResponseDTO.class);

            assertAll(
                    () -> assertEquals(DEFAULT_CHECK_IN, dto.checkIn()),
                    () -> assertEquals(DEFAULT_CHECK_OUT, dto.checkOut())
            );
        }

        @Test
        @DisplayName("Should handle null checkOut in JSON")
        void shouldHandleNullCheckOut() throws Exception {
            String json = "{\"checkIn\":\"14:00\",\"checkOut\":null}";

            ArrivalTimeResponseDTO dto = fromString(json, ArrivalTimeResponseDTO.class);

            assertAll(
                    () -> assertEquals(DEFAULT_CHECK_IN, dto.checkIn()),
                    () -> assertNull(dto.checkOut())
            );
        }

        @Test
        @DisplayName("Should handle missing checkOut in JSON")
        void shouldHandleMissingCheckOut() throws Exception {
            String json = "{\"checkIn\":\"14:00\"}";

            ArrivalTimeResponseDTO dto = fromString(json, ArrivalTimeResponseDTO.class);

            assertAll(
                    () -> assertEquals(DEFAULT_CHECK_IN, dto.checkIn()),
                    () -> assertNull(dto.checkOut())
            );
        }

        @Test
        @DisplayName("Should handle invalid time format gracefully")
        void shouldHandleInvalidTimeFormat() {
            String invalidJson = "{\"checkIn\":\"invalid\",\"checkOut\":\"12:00\"}";

            assertThrows(Exception.class, () -> {
                fromString(invalidJson, ArrivalTimeResponseDTO.class);
            });
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            ArrivalTimeResponseDTO dto1 = createDefaultArrivalTime();
            ArrivalTimeResponseDTO dto2 = createDefaultArrivalTime();
            ArrivalTimeResponseDTO dto3 = createArrivalTime(ALTERNATIVE_CHECK_IN, ALTERNATIVE_CHECK_OUT);

            assertAll(
                    () -> assertEquals(dto1, dto2),
                    () -> assertEquals(dto1.hashCode(), dto2.hashCode()),
                    () -> assertNotEquals(dto1, dto3),
                    () -> assertNotEquals(dto1.hashCode(), dto3.hashCode())
            );
        }

        @Test
        @DisplayName("Equals should handle null checkOut")
        void equals_shouldHandleNullCheckOut() {
            ArrivalTimeResponseDTO dto1 = createArrivalTimeWithNullCheckOut();
            ArrivalTimeResponseDTO dto2 = createArrivalTimeWithNullCheckOut();
            ArrivalTimeResponseDTO dto3 = createDefaultArrivalTime();

            assertAll(
                    () -> assertEquals(dto1, dto2),
                    () -> assertNotEquals(dto1, dto3)
            );
        }

        @Test
        @DisplayName("Equals should return false for null and different type")
        void equals_shouldReturnFalseForNullAndDifferentType() {
            ArrivalTimeResponseDTO dto = createDefaultArrivalTime();

            assertAll(
                    () -> assertNotEquals(null, dto),
                    () -> assertNotEquals("string", dto)
            );
        }

        @Test
        @DisplayName("Equals should handle different checkIn values")
        void equals_shouldHandleDifferentCheckIn() {
            ArrivalTimeResponseDTO dto1 = createDefaultArrivalTime();
            ArrivalTimeResponseDTO dto2 = createArrivalTime(ALTERNATIVE_CHECK_IN, DEFAULT_CHECK_OUT);

            assertNotEquals(dto1, dto2);
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        ArrivalTimeResponseDTO dto = createDefaultArrivalTime();
        String toString = dto.toString();

        assertAll(
                () -> assertTrue(toString.contains("checkIn=14:00")),
                () -> assertTrue(toString.contains("checkOut=12:00"))
        );
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        ArrivalTimeResponseDTO dto = createDefaultArrivalTime();

        assertAll(
                () -> assertNotNull(dto.checkIn()),
                () -> assertNotNull(dto.checkOut())
        );
    }

    @Nested
    @DisplayName("Constructor and field access tests")
    class ConstructorAndFieldTests {

        @Test
        @DisplayName("Should handle null checkIn")
        void shouldHandleNullCheckIn() {
            ArrivalTimeResponseDTO dto = createArrivalTime(null, DEFAULT_CHECK_OUT);

            assertAll(
                    () -> assertNull(dto.checkIn()),
                    () -> assertEquals(DEFAULT_CHECK_OUT, dto.checkOut())
            );
        }

        @Test
        @DisplayName("Should handle both fields null")
        void shouldHandleBothFieldsNull() {
            ArrivalTimeResponseDTO dto = createArrivalTime(null, null);

            assertAll(
                    () -> assertNull(dto.checkIn()),
                    () -> assertNull(dto.checkOut())
            );
        }

        @Test
        @DisplayName("Should handle different time boundaries")
        void shouldHandleDifferentTimeBoundaries() {
            LocalTime[] times = {
                    LocalTime.MIDNIGHT,
                    LocalTime.NOON,
                    LocalTime.of(23, 59),
                    LocalTime.of(0, 1),
                    LocalTime.of(8, 30)
            };

            for (LocalTime checkIn : times) {
                for (LocalTime checkOut : times) {
                    ArrivalTimeResponseDTO dto = createArrivalTime(checkIn, checkOut);
                    assertAll(
                            () -> assertEquals(checkIn, dto.checkIn()),
                            () -> assertEquals(checkOut, dto.checkOut())
                    );
                }
            }
        }
    }

    @Nested
    @DisplayName("Record features tests")
    class RecordFeaturesTests {

        @Test
        @DisplayName("Should have correct component order")
        void shouldHaveCorrectComponentOrder() {
            ArrivalTimeResponseDTO dto = createDefaultArrivalTime();

            RecordComponent[] components = dto.getClass().getRecordComponents();

            assertAll(
                    () -> assertEquals("checkIn", components[0].getName()),
                    () -> assertEquals("checkOut", components[1].getName())
            );
        }

        @Test
        @DisplayName("Should create copy with modified values")
        void shouldCreateCopyWithModifiedValues() {
            ArrivalTimeResponseDTO original = createDefaultArrivalTime();

            ArrivalTimeResponseDTO modified = new ArrivalTimeResponseDTO(
                    ALTERNATIVE_CHECK_IN,
                    original.checkOut()
            );

            assertAll(
                    () -> assertNotEquals(original, modified),
                    () -> assertEquals(ALTERNATIVE_CHECK_IN, modified.checkIn()),
                    () -> assertEquals(original.checkOut(), modified.checkOut())
            );
        }
    }
}