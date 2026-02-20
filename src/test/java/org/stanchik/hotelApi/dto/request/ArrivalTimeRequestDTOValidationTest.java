package org.stanchik.hotelApi.dto.request;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("ArrivalTimeRequestDTO validation tests")
class ArrivalTimeRequestDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private ArrivalTimeRequestDTO validDto() {
        return new ArrivalTimeRequestDTO(LocalTime.of(14, 0), LocalTime.of(12, 0));
    }

    private Set<ConstraintViolation<ArrivalTimeRequestDTO>> validate(ArrivalTimeRequestDTO dto) {
        return validator.validate(dto);
    }

    private static void assertNoViolations(Set<? extends ConstraintViolation<?>> violations) {
        assertTrue(violations.isEmpty());
    }

    private static void assertHasViolation(Set<? extends ConstraintViolation<?>> violations, String propertyPath) {
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> propertyPath.equals(v.getPropertyPath().toString())),
                "Expected violation for propertyPath: " + propertyPath
        );
    }

    @Test
    @DisplayName("Valid DTO should have no violations")
    void validDto_shouldHaveNoViolations() {
        assertNoViolations(validate(validDto()));
    }

    @Nested
    @DisplayName("CheckIn field tests")
    class CheckInTests {

        @Test
        @DisplayName("Null should fail")
        void null_shouldFail() {
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(null, LocalTime.of(12, 0));
            var violations = validate(dto);

            assertHasViolation(violations, "checkIn");
            assertEquals(1, violations.size());
        }

        @ParameterizedTest
        @ValueSource(strings = {"00:00", "06:00", "12:00", "14:00", "23:59"})
        @DisplayName("Valid check-in times should pass")
        void validTimes_shouldPass(String timeStr) {
            LocalTime time = LocalTime.parse(timeStr);
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(time, LocalTime.of(12, 0));
            assertNoViolations(validate(dto));
        }

        @Test
        @DisplayName("Any LocalTime value should pass (no constraints besides @NotNull)")
        void anyLocalTime_shouldPass() {
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(
                LocalTime.of(1, 1), 
                LocalTime.of(12, 0)
            );
            assertNoViolations(validate(dto));
        }
    }

    @Nested
    @DisplayName("CheckOut field tests")
    class CheckOutTests {

        @Test
        @DisplayName("Null should pass (optional)")
        void null_shouldPass() {
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(LocalTime.of(14, 0), null);
            assertNoViolations(validate(dto));
        }

        @ParameterizedTest
        @ValueSource(strings = {"00:00", "10:00", "12:00", "14:00", "23:59"})
        @DisplayName("Valid check-out times should pass")
        void validTimes_shouldPass(String timeStr) {
            LocalTime time = LocalTime.parse(timeStr);
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(LocalTime.of(14, 0), time);
            assertNoViolations(validate(dto));
        }
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        ArrivalTimeRequestDTO dto = validDto();
        
        assertEquals(LocalTime.of(14, 0), dto.checkIn());
        assertEquals(LocalTime.of(12, 0), dto.checkOut());
    }

    @Test
    @DisplayName("Equals and hashCode should work")
    void equalsAndHashCode_shouldWork() {
        ArrivalTimeRequestDTO dto1 = validDto();
        ArrivalTimeRequestDTO dto2 = validDto();
        ArrivalTimeRequestDTO dto3 = new ArrivalTimeRequestDTO(LocalTime.of(15, 0), LocalTime.of(11, 0));

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1, dto3);
    }

    @Test
    @DisplayName("ToString should contain fields")
    void toString_shouldContainFields() {
        ArrivalTimeRequestDTO dto = validDto();
        String toString = dto.toString();
        
        assertTrue(toString.contains("checkIn=14:00"));
        assertTrue(toString.contains("checkOut=12:00"));
    }

    @Nested
    @DisplayName("ArrivalTimeRequestDTO JSON serialization/deserialization tests")
    class ArrivalTimeJsonTests {

        @Test
        @DisplayName("serializes time as HH:mm")
        void serializes() throws Exception {
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(LocalTime.of(14, 0), LocalTime.of(12, 0));
            JsonNode json = toJson(dto);

            assertEquals("14:00", json.get("checkIn").asText());
            assertEquals("12:00", json.get("checkOut").asText());
        }

        @Test
        @DisplayName("deserializes time from HH:mm")
        void deserializes() throws Exception {
            ArrivalTimeRequestDTO dto = fromString(
                    "{\"checkIn\":\"14:00\",\"checkOut\":\"12:00\"}",
                    ArrivalTimeRequestDTO.class
            );

            assertEquals(LocalTime.of(14, 0), dto.checkIn());
            assertEquals(LocalTime.of(12, 0), dto.checkOut());
        }
    }
}