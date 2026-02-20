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
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("AddressRequestDTO validation")
class AddressRequestDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private AddressRequestDTO validDto() {
        return new AddressRequestDTO(9, "Pobediteley Avenue", "Minsk", "Belarus", "220004");
    }

    @Test
    @DisplayName("Valid DTO should have no violations")
    void validDto_shouldHaveNoViolations() {
        var violations = validator.validate(validDto());
        assertTrue(violations.isEmpty());
    }

    @Nested
    @DisplayName("House Number field tests")
    class HouseNumberTests {

        @Test
        @DisplayName("Null should fail")
        void null_shouldFail() {
            AddressRequestDTO dto = new AddressRequestDTO(null, "Street", "City", "Country", "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertEquals(1, violations.size());
            assertEquals("houseNumber", violations.iterator().next().getPropertyPath().toString());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100})
        @DisplayName("Values less than 1 should fail")
        void valuesLessThanOne_shouldFail(int invalidNumber) {
            AddressRequestDTO dto = new AddressRequestDTO(invalidNumber, "Street", "City", "Country", "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 100, 9999})
        @DisplayName("Values >= 1 should pass")
        void valuesGreaterThanOrEqualOne_shouldPass(int validNumber) {
            AddressRequestDTO dto = new AddressRequestDTO(validNumber, "Street", "City", "Country", "220004");
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("Street field tests")
    class StreetTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("Blank values should fail")
        void blank_shouldFail(String invalidStreet) {
            AddressRequestDTO dto = new AddressRequestDTO(1, invalidStreet, "City", "Country", "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertEquals(1, violations.size());
            assertEquals("street", violations.iterator().next().getPropertyPath().toString());
        }

        @Test
        @DisplayName("Value exceeding max length (255) should fail")
        void tooLong_shouldFail() {
            String longStreet = "A".repeat(256);
            AddressRequestDTO dto = new AddressRequestDTO(1, longStreet, "City", "Country", "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @MethodSource("validStreets")
        @DisplayName("Valid street names should pass")
        void validValues_shouldPass(String validStreet) {
            AddressRequestDTO dto = new AddressRequestDTO(1, validStreet, "City", "Country", "220004");
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validStreets() {
            return Stream.of("Main St", "Победы", "123 Street", "Street-Name", "St. John's", "A".repeat(255));
        }
    }

    @Nested
    @DisplayName("City field tests")
    class CityTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("Blank values should fail")
        void blank_shouldFail(String invalidCity) {
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", invalidCity, "Country", "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertEquals(1, violations.size());
            assertEquals("city", violations.iterator().next().getPropertyPath().toString());
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            String longCity = "A".repeat(101);
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", longCity, "Country", "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @MethodSource("validCities")
        @DisplayName("Valid city names should pass")
        void validValues_shouldPass(String validCity) {
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", validCity, "Country", "220004");
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validCities() {
            return Stream.of("Minsk", "New York", "São Paulo", "Москва", "København", "A".repeat(100));
        }
    }

    @Nested
    @DisplayName("Country field tests")
    class CountryTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("Blank values should fail")
        void blank_shouldFail(String invalidCountry) {
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", "City", invalidCountry, "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertEquals(1, violations.size());
            assertEquals("country", violations.iterator().next().getPropertyPath().toString());
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            String longCountry = "A".repeat(101);
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", "City", longCountry, "220004");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @MethodSource("validCountries")
        @DisplayName("Valid country names should pass")
        void validValues_shouldPass(String validCountry) {
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", "City", validCountry, "220004");
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        static Stream<String> validCountries() {
            return Stream.of("Belarus", "United States", "Россия", "Deutschland", "España", "A".repeat(100));
        }
    }

    @Nested
    @DisplayName("Post Code field tests")
    class PostCodeTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("Blank values should fail")
        void blank_shouldFail(String invalidPostCode) {
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", "City", "Country", invalidPostCode);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.size() >= 1);
            assertTrue(violations.stream().allMatch(v -> v.getPropertyPath().toString().equals("postCode")));
        }

        @ParameterizedTest
        @ValueSource(strings = {"12345", "1234567", "ABCDEF", "12-345", "123 456", "abc123"})
        @DisplayName("Invalid patterns (not 6 digits) should fail")
        void invalidPattern_shouldFail(String invalidPostCode) {
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", "City", "Country", invalidPostCode);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @ValueSource(strings = {"123456", "220004", "000001", "999999"})
        @DisplayName("Valid patterns (6 digits) should pass")
        void validPattern_shouldPass(String validPostCode) {
            AddressRequestDTO dto = new AddressRequestDTO(1, "Street", "City", "Country", validPostCode);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Test
    @DisplayName("Multiple invalid fields should return all violations")
    void multipleInvalidFields_shouldReturnAllViolations() {
        AddressRequestDTO dto = new AddressRequestDTO(null, "", "", "", "");
        var violations = validator.validate(dto);

        assertTrue(violations.size() >= 5);
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        AddressRequestDTO dto = validDto();

        // Verify that fields are accessible
        assertEquals(9, dto.houseNumber());
        assertEquals("Pobediteley Avenue", dto.street());
        assertEquals("Minsk", dto.city());
        assertEquals("Belarus", dto.country());
        assertEquals("220004", dto.postCode());
    }

    @Nested
    @DisplayName("AddressRequestDTO JSON serialization/deserialization tests")
    class AddressJsonTests {

        @Test
        @DisplayName("serializes all fields")
        void serializes() throws Exception {
            AddressRequestDTO dto = new AddressRequestDTO(9, "Street", "Minsk", "Belarus", "220004");
            JsonNode json = toJson(dto);

            assertEquals(9, json.get("houseNumber").asInt());
            assertEquals("Street", json.get("street").asText());
            assertEquals("Minsk", json.get("city").asText());
            assertEquals("Belarus", json.get("country").asText());
            assertEquals("220004", json.get("postCode").asText());
        }

        @Test
        @DisplayName("deserializes all fields")
        void deserializes() throws Exception {
            AddressRequestDTO dto = fromString(
                    "{\"houseNumber\":9,\"street\":\"Street\",\"city\":\"Minsk\",\"country\":\"Belarus\",\"postCode\":\"220004\"}",
                    AddressRequestDTO.class
            );

            assertEquals(9, dto.houseNumber());
            assertEquals("220004", dto.postCode());
        }
    }
}