package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.util.TestDataFactory;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.mapper;

@DisplayName("HistogramResponseDTO tests")
class HistogramResponseDTOTest {

    @Test
    @DisplayName("Create DTO with valid data")
    void createDto_withValidData_shouldSetData() {
        Map<String, Long> data = Map.of("Minsk", 5L, "Moscow", 3L);
        HistogramResponseDTO dto = new HistogramResponseDTO(data);

        assertEquals(data, dto.data());
    }

    @Test
    @DisplayName("Create DTO with empty map")
    void createDto_withEmptyMap_shouldSetEmptyMap() {
        Map<String, Long> data = Map.of();
        HistogramResponseDTO dto = new HistogramResponseDTO(data);

        assertTrue(dto.data().isEmpty());
    }

    @Test
    @DisplayName("Create DTO with null map")
    void createDto_withNullMap_shouldSetNull() {
        HistogramResponseDTO dto = new HistogramResponseDTO(null);

        assertNull(dto.data());
    }

    @Nested
    @DisplayName("@JsonValue serialization tests")
    class JsonValueSerializationTests {

        @Test
        @DisplayName("Should serialize to JSON as the map directly")
        void shouldSerializeToJsonAsMap() throws Exception {
            HistogramResponseDTO dto = TestDataFactory.histogramResponseSample();

            String json = org.stanchik.hotelApi.testutil.JacksonTestUtil.toString(dto);

            assertEquals("{\"Minsk\":5,\"Moscow\":3,\"Mogilev\":2}", json);
        }

        @Test
        @DisplayName("Should deserialize from JSON as the map directly")
        void shouldDeserializeFromJsonAsMap() throws Exception {
            String json = "{\"Minsk\":5,\"Moscow\":3,\"Mogilev\":2}";

            Map<String, Long> map = mapper().readValue(json, new TypeReference<>() {});
            HistogramResponseDTO dto = new HistogramResponseDTO(map);

            Map<String, Long> expected = new LinkedHashMap<>();
            expected.put("Minsk", 5L);
            expected.put("Moscow", 3L);
            expected.put("Mogilev", 2L);

            assertEquals(expected, dto.data());
        }

        @Test
        @DisplayName("Should handle empty map serialization")
        void shouldHandleEmptyMap() throws Exception {
            HistogramResponseDTO dto = new HistogramResponseDTO(Map.of());

            String json = org.stanchik.hotelApi.testutil.JacksonTestUtil.toString(dto);

            assertEquals("{}", json);
        }

        @Test
        @DisplayName("Should handle single entry map")
        void shouldHandleSingleEntry() throws Exception {
            HistogramResponseDTO dto = new HistogramResponseDTO(Map.of("Minsk", 1L));

            String json = org.stanchik.hotelApi.testutil.JacksonTestUtil.toString(dto);

            assertEquals("{\"Minsk\":1}", json);
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            Map<String, Long> data1 = Map.of("Minsk", 5L, "Moscow", 3L);
            Map<String, Long> data2 = Map.of("Minsk", 5L, "Moscow", 3L);
            Map<String, Long> data3 = Map.of("Minsk", 5L, "Moscow", 4L);

            HistogramResponseDTO dto1 = new HistogramResponseDTO(data1);
            HistogramResponseDTO dto2 = new HistogramResponseDTO(data2);
            HistogramResponseDTO dto3 = new HistogramResponseDTO(data3);

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());

            assertNotEquals(dto1, dto3);
            assertNotEquals(dto1.hashCode(), dto3.hashCode());
        }

        @Test
        @DisplayName("Equals should handle null")
        void equals_shouldHandleNull() {
            HistogramResponseDTO dto = new HistogramResponseDTO(Map.of("Minsk", 5L));

            assertNotEquals(null, dto);
        }
    }

    @Test
    @DisplayName("ToString should contain data")
    void toString_shouldContainData() {
        HistogramResponseDTO dto = TestDataFactory.histogramResponseSample();
        String toString = dto.toString();

        assertTrue(toString.contains("data={Minsk=5, Moscow=3, Mogilev=2}"));
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        Map<String, Long> originalData = new LinkedHashMap<>();
        originalData.put("Minsk", 5L);

        HistogramResponseDTO dto = new HistogramResponseDTO(originalData);

        originalData.put("Moscow", 3L);

        assertEquals(originalData, dto.data());
    }

    @Test
    @DisplayName("Should work with different value types")
    void shouldWorkWithDifferentValueTypes() {
        Map<String, Long> data = new LinkedHashMap<>();
        data.put("Free WiFi", 20L);
        data.put("Parking", 15L);
        data.put("Pool", 5L);

        HistogramResponseDTO dto = new HistogramResponseDTO(data);

        assertEquals(20L, dto.data().get("Free WiFi"));
        assertEquals(15L, dto.data().get("Parking"));
        assertEquals(5L, dto.data().get("Pool"));
    }

    @Nested
    @DisplayName("HistogramResponseDTO")
    class Histogram {

        @Test
        @DisplayName("serializes as map because of @JsonValue")
        void serializesAsMap() throws Exception {
            HistogramResponseDTO dto = new HistogramResponseDTO(Map.of("Minsk", 1L));
            JsonNode json = toJson(dto);

            org.junit.jupiter.api.Assertions.assertEquals(1L, json.get("Minsk").asLong());
        }

        @Test
        @DisplayName("deserializes from map because of @JsonValue")
        void deserializesFromMap() throws Exception {
            Map<String, Long> map = mapper().readValue("{\"Minsk\":1}", new TypeReference<>() {});
            HistogramResponseDTO dto = new HistogramResponseDTO(map);

            org.junit.jupiter.api.Assertions.assertEquals(Map.of("Minsk", 1L), dto.data());
        }
    }
}