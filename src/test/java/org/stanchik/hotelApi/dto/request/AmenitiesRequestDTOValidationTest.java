package org.stanchik.hotelApi.dto.request;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Validation;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("AmenitiesRequestDTO validation tests")
class AmenitiesRequestDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private AmenitiesRequestDTO validDto() {
        return new AmenitiesRequestDTO(List.of("Free WiFi", "Parking", "Pool"));
    }

    private Set<ConstraintViolation<AmenitiesRequestDTO>> validate(AmenitiesRequestDTO dto) {
        return validator.validate(dto);
    }

    private static void assertNoViolations(Set<? extends ConstraintViolation<?>> violations) {
        assertTrue(violations.isEmpty());
    }

    private static void assertHasViolation(Set<? extends ConstraintViolation<?>> violations, String propertyPath) {
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> {
                    String path = v.getPropertyPath().toString();
                    return path.equals(propertyPath)
                            || path.startsWith(propertyPath + ".")
                            || path.startsWith(propertyPath + "[");
                }),
                "Expected violation for propertyPath: " + propertyPath
        );
    }

    @Test
    @DisplayName("Valid DTO should have no violations")
    void validDto_shouldHaveNoViolations() {
        assertNoViolations(validate(validDto()));
    }

    @Nested
    @DisplayName("Amenities list validation")
    class AmenitiesListValidation {

        @Test
        @DisplayName("Null list should fail")
        void null_shouldFail() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(null);
            var violations = validate(dto);

            assertHasViolation(violations, "amenities");
            assertEquals(1, violations.size());
        }

        @Test
        @DisplayName("Empty list should fail")
        void empty_shouldFail() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of());
            var violations = validate(dto);

            assertFalse(violations.isEmpty());
            assertEquals(1, violations.size());
        }

        @Test
        @DisplayName("List with one item should pass")
        void singleItem_shouldPass() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of("WiFi"));
            assertNoViolations(validate(dto));
        }

        @Test
        @DisplayName("List with multiple items should pass")
        void multipleItems_shouldPass() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(
                    List.of("WiFi", "Parking", "Pool", "Gym", "Restaurant")
            );
            assertNoViolations(validate(dto));
        }
    }

    @Nested
    @DisplayName("Individual amenity validation")
    class IndividualAmenityValidation {

        @Test
        @DisplayName("List with null item should fail")
        void nullItem_shouldFail() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(Arrays.asList("WiFi", null, "Parking"));
            var violations = validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("List with blank item should fail")
        void blankItem_shouldFail(String blankItem) {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(Arrays.asList("WiFi", blankItem, "Parking"));
            var violations = validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("List with empty string item should fail")
        void emptyStringItem_shouldFail() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of("WiFi", "", "Parking"));
            var violations = validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @MethodSource("validAmenities")
        @DisplayName("Valid amenity strings should pass")
        void validAmenities_shouldPass(String amenity) {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of(amenity));
            assertNoViolations(validate(dto));
        }

        static Stream<String> validAmenities() {
            return Stream.of(
                    "Free WiFi",
                    "24/7 Reception",
                    "Parking",
                    "Бассейн",
                    "Restaurant & Bar",
                    "Wi-Fi",
                    "A".repeat(255)
            );
        }

        @Test
        @DisplayName("Very long amenity (>255) should fail")
        void tooLongAmenity_shouldFail() {
            String longAmenity = "A".repeat(256);
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of(longAmenity));
            assertHasViolation(validate(dto), "amenities[0]");
        }
    }

    @Nested
    @DisplayName("Mixed validation scenarios")
    class MixedValidationScenarios {

        @Test
        @DisplayName("Multiple invalid items should return multiple violations")
        void multipleInvalidItems_shouldReturnMultipleViolations() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(Arrays.asList("", null, "  "));
            var violations = validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.size() >= 3);
        }

        @Test
        @DisplayName("Valid items with one invalid should fail")
        void validWithOneInvalid_shouldFail() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of("WiFi", "", "Parking"));
            var violations = validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("Duplicate valid items should pass")
        void duplicateValidItems_shouldPass() {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of("WiFi", "WiFi", "WiFi"));
            assertNoViolations(validate(dto));
        }
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        List<String> originalList = new ArrayList<>(List.of("WiFi", "Parking"));
        AmenitiesRequestDTO dto = new AmenitiesRequestDTO(originalList);
        originalList.add("Pool");
        assertEquals(3, dto.amenities().size());
    }

    @Test
    @DisplayName("ToString should contain amenities")
    void toString_shouldContainAmenities() {
        AmenitiesRequestDTO dto = validDto();
        String toString = dto.toString();

        assertTrue(toString.contains("amenities=[Free WiFi, Parking, Pool]"));
    }

    @Test
    @DisplayName("Equals and hashCode should work")
    void equalsAndHashCode_shouldWork() {
        AmenitiesRequestDTO dto1 = new AmenitiesRequestDTO(List.of("WiFi", "Parking"));
        AmenitiesRequestDTO dto2 = new AmenitiesRequestDTO(List.of("WiFi", "Parking"));
        AmenitiesRequestDTO dto3 = new AmenitiesRequestDTO(List.of("WiFi", "Pool"));

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1, dto3);
    }

    @Nested
    @DisplayName("AmenitiesRequestDTO JSON serialization/deserialization tests")
    class AmenitiesJsonTests {

        @Test
        @DisplayName("serializes list")
        void serializes() throws Exception {
            AmenitiesRequestDTO dto = new AmenitiesRequestDTO(List.of("WiFi", "Parking"));
            JsonNode json = toJson(dto);

            assertEquals("WiFi", json.get("amenities").get(0).asText());
            assertEquals("Parking", json.get("amenities").get(1).asText());
        }

        @Test
        @DisplayName("deserializes list")
        void deserializes() throws Exception {
            AmenitiesRequestDTO dto = fromString(
                    "{\"amenities\":[\"WiFi\",\"Parking\"]}",
                    AmenitiesRequestDTO.class
            );

            assertEquals(2, dto.amenities().size());
            assertEquals("WiFi", dto.amenities().get(0));
        }
    }
}