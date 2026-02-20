package org.stanchik.hotelApi.dto.request;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.lang.reflect.RecordComponent;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.*;

@DisplayName("ContactsRequestDTO validation tests")
class ContactsRequestDTOValidationTest {

    private static Validator validator;
    private static final String DEFAULT_PHONE = "+375 17 309-80-00";
    private static final int DEFAULT_DISPLAY_ORDER = 0;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private ContactsRequestDTO createValidDto() {
        return new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, DEFAULT_PHONE, DEFAULT_DISPLAY_ORDER);
    }

    private ContactsRequestDTO createDtoWithContactType(ContactMethodTypeEnum type) {
        return new ContactsRequestDTO(type, DEFAULT_PHONE, DEFAULT_DISPLAY_ORDER);
    }

    private ContactsRequestDTO createDtoWithContactValue(String value) {
        return new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, value, DEFAULT_DISPLAY_ORDER);
    }

    private ContactsRequestDTO createDtoWithDisplayOrder(Integer order) {
        return new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, DEFAULT_PHONE, order);
    }

    private ContactsRequestDTO createDto(ContactMethodTypeEnum type, String value, Integer order) {
        return new ContactsRequestDTO(type, value, order);
    }

    @Test
    @DisplayName("Valid DTO should have no violations")
    void validDto_shouldHaveNoViolations() {
        var violations = validator.validate(createValidDto());
        assertTrue(violations.isEmpty());
    }

    @Nested
    @DisplayName("ContactType field tests")
    class ContactTypeTests {

        @Test
        @DisplayName("Null should fail")
        void null_shouldFail() {
            ContactsRequestDTO dto = createDtoWithContactType(null);
            var violations = validator.validate(dto);

            assertAll(
                    () -> assertFalse(violations.isEmpty()),
                    () -> assertEquals(1, violations.size()),
                    () -> assertEquals("contactType", violations.iterator().next().getPropertyPath().toString())
            );
        }

        @ParameterizedTest
        @EnumSource(ContactMethodTypeEnum.class)
        @DisplayName("All enum values should pass")
        void allEnumValues_shouldPass(ContactMethodTypeEnum type) {
            ContactsRequestDTO dto = createDtoWithContactType(type);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("ContactValue field tests")
    class ContactValueTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("Blank values should fail")
        void blank_shouldFail(String invalidValue) {
            ContactsRequestDTO dto = createDtoWithContactValue(invalidValue);
            var violations = validator.validate(dto);

            assertAll(
                    () -> assertFalse(violations.isEmpty()),
                    () -> assertEquals(1, violations.size()),
                    () -> assertEquals("contactValue", violations.iterator().next().getPropertyPath().toString())
            );
        }

        @Test
        @DisplayName("Value exceeding max length (255) should fail")
        void tooLong_shouldFail() {
            String longValue = "a".repeat(256);
            ContactsRequestDTO dto = createDtoWithContactValue(longValue);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("Value at max length should pass")
        void maxLength_shouldPass() {
            String maxValue = "a".repeat(255);
            ContactsRequestDTO dto = createDtoWithContactValue(maxValue);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        @ParameterizedTest
        @MethodSource("org.stanchik.hotelApi.dto.request.ContactsRequestDTOValidationTest#validContactValues")
        @DisplayName("Valid contact values should pass")
        void validValues_shouldPass(String validValue) {
            ContactsRequestDTO dto = createDtoWithContactValue(validValue);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    static Stream<String> validContactValues() {
        return Stream.of(
                "+375 17 309-80-00",
                "test@email.com",
                "@telegram",
                "https://website.com",
                "123-456-789",
                "A".repeat(255)
        );
    }

    @Nested
    @DisplayName("DisplayOrder field tests")
    class DisplayOrderTests {

        @Test
        @DisplayName("Null should pass (optional)")
        void null_shouldPass() {
            ContactsRequestDTO dto = createDtoWithDisplayOrder(null);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 10, 100, -1, -100})
        @DisplayName("Any integer value should pass")
        void anyInteger_shouldPass(int order) {
            ContactsRequestDTO dto = createDtoWithDisplayOrder(order);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        @Test
        @DisplayName("Zero should pass")
        void zero_shouldPass() {
            ContactsRequestDTO dto = createDtoWithDisplayOrder(0);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        @Test
        @DisplayName("Positive numbers should pass")
        void positiveNumbers_shouldPass() {
            ContactsRequestDTO dto = createDtoWithDisplayOrder(999);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        @Test
        @DisplayName("Negative numbers should pass")
        void negativeNumbers_shouldPass() {
            ContactsRequestDTO dto = createDtoWithDisplayOrder(-999);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Test
    @DisplayName("Multiple invalid fields should return all violations")
    void multipleInvalidFields_shouldReturnAllViolations() {
        ContactsRequestDTO dto = createDto(null, "", 0);
        var violations = validator.validate(dto);

        assertEquals(2, violations.size());
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        ContactsRequestDTO dto = createValidDto();

        assertAll(
                () -> assertEquals(ContactMethodTypeEnum.PHONE, dto.contactType()),
                () -> assertEquals(DEFAULT_PHONE, dto.contactValue()),
                () -> assertEquals(DEFAULT_DISPLAY_ORDER, dto.displayOrder())
        );
    }

    @Nested
    @DisplayName("Edge cases tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle all fields null")
        void shouldHandleAllFieldsNull() {
            ContactsRequestDTO dto = createDto(null, null, null);
            var violations = validator.validate(dto);

            assertEquals(2, violations.size()); // contactType and contactValue are required
        }

        @Test
        @DisplayName("Should handle empty contact value with null type")
        void shouldHandleEmptyContactValueWithNullType() {
            ContactsRequestDTO dto = createDto(null, "", null);
            var violations = validator.validate(dto);

            assertEquals(2, violations.size());
        }

        @Test
        @DisplayName("Should handle special characters in contact value")
        void shouldHandleSpecialCharacters() {
            ContactsRequestDTO dto = createDtoWithContactValue("!@#$%^&*()_+");
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty()); // No pattern restriction on contactValue
        }

        @Test
        @DisplayName("Should handle very long contact value")
        void shouldHandleVeryLongContactValue() {
            String veryLong = "a".repeat(255);
            ContactsRequestDTO dto = createDtoWithContactValue(veryLong);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("ContactsRequestDTO JSON serialization/deserialization tests")
    class ContactsJsonTests {

        @Test
        @DisplayName("serializes enum as string")
        void serializes() throws Exception {
            ContactsRequestDTO dto = createDto(ContactMethodTypeEnum.PHONE, "+375", 0);
            JsonNode json = toJson(dto);

            assertAll(
                    () -> assertEquals("PHONE", json.get("contactType").asText()),
                    () -> assertEquals("+375", json.get("contactValue").asText()),
                    () -> assertEquals(0, json.get("displayOrder").asInt())
            );
        }

        @Test
        @DisplayName("serializes with null displayOrder")
        void serializesWithNullDisplayOrder() throws Exception {
            ContactsRequestDTO dto = createDto(ContactMethodTypeEnum.PHONE, "+375", null);
            JsonNode json = toJson(dto);

            assertAll(
                    () -> assertEquals("PHONE", json.get("contactType").asText()),
                    () -> assertEquals("+375", json.get("contactValue").asText()),
                    () -> assertTrue(json.get("displayOrder").isNull())
            );
        }

        @Test
        @DisplayName("deserializes correctly")
        void deserializes() throws Exception {
            String json = """
                    {
                        "contactType": "EMAIL",
                        "contactValue": "a@b.com",
                        "displayOrder": 1
                    }
                    """;

            ContactsRequestDTO dto = fromString(json, ContactsRequestDTO.class);

            assertAll(
                    () -> assertEquals(ContactMethodTypeEnum.EMAIL, dto.contactType()),
                    () -> assertEquals("a@b.com", dto.contactValue()),
                    () -> assertEquals(1, dto.displayOrder())
            );
        }

        @Test
        @DisplayName("deserializes with missing displayOrder")
        void deserializesWithMissingDisplayOrder() throws Exception {
            String json = """
                    {
                        "contactType": "EMAIL",
                        "contactValue": "a@b.com"
                    }
                    """;

            ContactsRequestDTO dto = fromString(json, ContactsRequestDTO.class);

            assertAll(
                    () -> assertEquals(ContactMethodTypeEnum.EMAIL, dto.contactType()),
                    () -> assertEquals("a@b.com", dto.contactValue()),
                    () -> assertNull(dto.displayOrder())
            );
        }

        @Test
        @DisplayName("deserializes with all enum types")
        void deserializesWithAllEnumTypes() throws Exception {
            for (ContactMethodTypeEnum type : ContactMethodTypeEnum.values()) {
                String json = String.format("""
                        {
                            "contactType": "%s",
                            "contactValue": "value"
                        }
                        """, type);

                ContactsRequestDTO dto = fromString(json, ContactsRequestDTO.class);
                assertEquals(type, dto.contactType());
            }
        }

        @Test
        @DisplayName("roundtrip serialization/deserialization preserves data")
        void roundtripPreservesData() throws Exception {
            ContactsRequestDTO original = createValidDto();
            ContactsRequestDTO deserialized = roundTrip(original, ContactsRequestDTO.class);

            assertEquals(original, deserialized);
        }

        @Test
        @DisplayName("handles invalid enum value gracefully")
        void handlesInvalidEnumValue() {
            String invalidJson = """
                    {
                        "contactType": "INVALID_TYPE",
                        "contactValue": "value"
                    }
                    """;

            assertThrows(Exception.class, () -> {
                fromString(invalidJson, ContactsRequestDTO.class);
            });
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            ContactsRequestDTO dto1 = createValidDto();
            ContactsRequestDTO dto2 = createValidDto();
            ContactsRequestDTO dto3 = createDto(ContactMethodTypeEnum.EMAIL, "test@test.com", 1);

            assertAll(
                    () -> assertEquals(dto1, dto2),
                    () -> assertEquals(dto1.hashCode(), dto2.hashCode()),
                    () -> assertNotEquals(dto1, dto3),
                    () -> assertNotEquals(dto1.hashCode(), dto3.hashCode())
            );
        }

        @Test
        @DisplayName("Equals should handle null fields")
        void equals_shouldHandleNullFields() {
            ContactsRequestDTO dto1 = createDto(ContactMethodTypeEnum.PHONE, "+123", null);
            ContactsRequestDTO dto2 = createDto(ContactMethodTypeEnum.PHONE, "+123", null);
            ContactsRequestDTO dto3 = createDto(ContactMethodTypeEnum.PHONE, "+123", 0);

            assertAll(
                    () -> assertEquals(dto1, dto2),
                    () -> assertNotEquals(dto1, dto3)
            );
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        ContactsRequestDTO dto = createValidDto();
        String toString = dto.toString();

        assertAll(
                () -> assertTrue(toString.contains("contactType=PHONE")),
                () -> assertTrue(toString.contains("contactValue=+375 17 309-80-00")),
                () -> assertTrue(toString.contains("displayOrder=0"))
        );
    }

    @Nested
    @DisplayName("Record features tests")
    class RecordFeaturesTests {

        @Test
        @DisplayName("Should have correct component order")
        void shouldHaveCorrectComponentOrder() {
            ContactsRequestDTO dto = createValidDto();

            RecordComponent[] components = dto.getClass().getRecordComponents();

            assertAll(
                    () -> assertEquals("contactType", components[0].getName()),
                    () -> assertEquals("contactValue", components[1].getName()),
                    () -> assertEquals("displayOrder", components[2].getName())
            );
        }

        @Test
        @DisplayName("Should create copy with modified values")
        void shouldCreateCopyWithModifiedValues() {
            ContactsRequestDTO original = createValidDto();

            ContactsRequestDTO modified = new ContactsRequestDTO(
                    ContactMethodTypeEnum.EMAIL,
                    original.contactValue(),
                    original.displayOrder()
            );

            assertAll(
                    () -> assertNotEquals(original, modified),
                    () -> assertEquals(ContactMethodTypeEnum.EMAIL, modified.contactType()),
                    () -> assertEquals(original.contactValue(), modified.contactValue()),
                    () -> assertEquals(original.displayOrder(), modified.displayOrder())
            );
        }
    }
}