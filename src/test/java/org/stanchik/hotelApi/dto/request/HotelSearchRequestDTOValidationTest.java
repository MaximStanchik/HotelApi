package org.stanchik.hotelApi.dto.request;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("HotelSearchRequestDTO validation tests")
class HotelSearchRequestDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private HotelSearchRequestDTO validDto() {
        return new HotelSearchRequestDTO("Hilton", "Hilton", "Minsk", "Belarus", "Free WiFi");
    }

    @Test
    @DisplayName("Valid DTO should have no violations")
    void validDto_shouldHaveNoViolations() {
        var violations = validator.validate(validDto());
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("DTO with all null fields should pass (all optional)")
    void allNull_shouldPass() {
        HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, null, null, null);
        var violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Nested
    @DisplayName("Name field tests")
    class NameTests {

        @ParameterizedTest
        @NullSource
        @MethodSource("validNames")
        @DisplayName("Valid values should pass")
        void validValues_shouldPass(String name) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(name, null, null, null, null);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validNames() {
            return Stream.of("", "Hilton", "Grand Hotel", "A".repeat(100));
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO("A".repeat(101), null, null, null, null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
        }

        @ParameterizedTest
        @ValueSource(strings = {"Hotel@123", "Hotel#Name", "Hotel$", "Hotel^Name"})
        @DisplayName("Invalid characters should fail pattern")
        void invalidCharacters_shouldFail(String invalidName) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(invalidName, null, null, null, null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("Brand field tests")
    class BrandTests {

        @ParameterizedTest
        @NullSource
        @MethodSource("validBrands")
        @DisplayName("Valid values should pass")
        void validValues_shouldPass(String brand) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, brand, null, null, null);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validBrands() {
            return Stream.of("", "Hilton", "Marriott", "Hyatt", "A".repeat(100));
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, "A".repeat(101), null, null, null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("City field tests")
    class CityTests {

        @ParameterizedTest
        @NullSource
        @MethodSource("validCities")
        @DisplayName("Valid values should pass")
        void validValues_shouldPass(String city) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, city, null, null);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validCities() {
            return Stream.of("", "Minsk", "New York", "Москва", "A".repeat(100));
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, "A".repeat(101), null, null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("Country field tests")
    class CountryTests {

        @ParameterizedTest
        @NullSource
        @MethodSource("validCountries")
        @DisplayName("Valid values should pass")
        void validValues_shouldPass(String country) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, null, country, null);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validCountries() {
            return Stream.of("", "Belarus", "United States", "Россия", "A".repeat(100));
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, null, "A".repeat(101), null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("Amenity field tests")
    class AmenityTests {

        @ParameterizedTest
        @NullSource
        @MethodSource("validAmenities")
        @DisplayName("Valid values should pass")
        void validValues_shouldPass(String amenity) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, null, null, amenity);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validAmenities() {
            return Stream.of("", "Free WiFi", "Parking", "Бассейн", "A".repeat(255));
        }

        @Test
        @DisplayName("Value exceeding max length (255) should fail")
        void tooLong_shouldFail() {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, null, null, "A".repeat(256));
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("amenity")));
        }

        @ParameterizedTest
        @ValueSource(strings = {"@@@", "###", "!!!", "Free$WiFi", "Pool@Hotel"})
        @DisplayName("Invalid characters should fail pattern")
        void invalidCharacters_shouldFail(String invalidAmenity) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, null, null, invalidAmenity);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @ValueSource(strings = {"Free-WiFi", "Free'WiFi", "Free WiFi"})
        @DisplayName("Allowed special characters should pass")
        void allowedSpecialCharacters_shouldPass(String amenity) {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO(null, null, null, null, amenity);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("HotelSearchRequestDTO JSON serialization/deserialization tests")
    class HotelSearchJsonTests {

        @Test
        @DisplayName("serializes optional fields")
        void serializes() throws Exception {
            HotelSearchRequestDTO dto = new HotelSearchRequestDTO("n", "b", "c", "co", "a");
            JsonNode json = toJson(dto);

            assertEquals("n", json.get("name").asText());
            assertEquals("b", json.get("brand").asText());
            assertEquals("c", json.get("city").asText());
            assertEquals("co", json.get("country").asText());
            assertEquals("a", json.get("amenity").asText());
        }

        @Test
        @DisplayName("deserializes optional fields")
        void deserializes() throws Exception {
            HotelSearchRequestDTO dto = fromString(
                    "{\"name\":\"n\",\"brand\":\"b\",\"city\":\"c\",\"country\":\"co\",\"amenity\":\"a\"}",
                    HotelSearchRequestDTO.class
            );

            assertEquals("n", dto.name());
            assertEquals("a", dto.amenity());
        }
    }
}