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
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.*;

@DisplayName("HotelCreateRequestDTO validation tests")
class HotelCreateRequestDTOValidationTest {

    private static Validator validator;
    private AddressRequestDTO defaultAddress;
    private List<ContactsRequestDTO> defaultContacts;
    private ArrivalTimeRequestDTO defaultArrival;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @BeforeEach
    void init() {
        defaultAddress = new AddressRequestDTO(9, "Pobediteley Avenue", "Minsk", "Belarus", "220004");
        defaultContacts = List.of(
                new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+375 17 309-80-00", 0),
                new ContactsRequestDTO(ContactMethodTypeEnum.EMAIL, "doubletreeminsk.info@hilton.com", 1)
        );
        defaultArrival = new ArrivalTimeRequestDTO(LocalTime.of(14, 0), LocalTime.of(12, 0));
    }

    private HotelCreateRequestDTO createValidDto() {
        return new HotelCreateRequestDTO(
                "DoubleTree by Hilton Minsk",
                "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...",
                "Hilton",
                defaultAddress,
                defaultContacts,
                defaultArrival
        );
    }

    private HotelCreateRequestDTO createDtoWithName(String name) {
        return new HotelCreateRequestDTO(
                name,
                "Description",
                "Hilton",
                defaultAddress,
                defaultContacts,
                defaultArrival
        );
    }

    private HotelCreateRequestDTO createDtoWithDescription(String description) {
        return new HotelCreateRequestDTO(
                "Hotel Name",
                description,
                "Hilton",
                defaultAddress,
                defaultContacts,
                defaultArrival
        );
    }

    private HotelCreateRequestDTO createDtoWithBrand(String brand) {
        return new HotelCreateRequestDTO(
                "Hotel Name",
                "Description",
                brand,
                defaultAddress,
                defaultContacts,
                defaultArrival
        );
    }

    private HotelCreateRequestDTO createDtoWithAddress(AddressRequestDTO address) {
        return new HotelCreateRequestDTO(
                "Hotel Name",
                "Description",
                "Hilton",
                address,
                defaultContacts,
                defaultArrival
        );
    }

    private HotelCreateRequestDTO createDtoWithContacts(List<ContactsRequestDTO> contacts) {
        return new HotelCreateRequestDTO(
                "Hotel Name",
                "Description",
                "Hilton",
                defaultAddress,
                contacts,
                defaultArrival
        );
    }

    private HotelCreateRequestDTO createDtoWithArrivalTime(ArrivalTimeRequestDTO arrival) {
        return new HotelCreateRequestDTO(
                "Hotel Name",
                "Description",
                "Hilton",
                defaultAddress,
                defaultContacts,
                arrival
        );
    }

    @Test
    @DisplayName("Valid DTO should have no violations")
    void validDto_shouldHaveNoViolations() {
        var violations = validator.validate(createValidDto());
        assertTrue(violations.isEmpty());
    }

    @Nested
    @DisplayName("Name field tests")
    class NameTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("Blank values should fail")
        void blank_shouldFail(String invalidName) {
            HotelCreateRequestDTO dto = createDtoWithName(invalidName);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
        }

        @Test
        @DisplayName("Value shorter than min length (2) should fail")
        void tooShort_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithName("A");
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithName("A".repeat(101));
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @MethodSource("org.stanchik.hotelApi.dto.request.HotelCreateRequestDTOValidationTest#validNames")
        @DisplayName("Valid names should pass")
        void validNames_shouldPass(String validName) {
            HotelCreateRequestDTO dto = createDtoWithName(validName);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    static Stream<String> validNames() {
        return Stream.of("Hotel", "DoubleTree by Hilton", "Grand Hotel Palace", "A".repeat(100));
    }

    @Nested
    @DisplayName("Description field tests")
    class DescriptionTests {

        @Test
        @DisplayName("Null should pass (optional)")
        void null_shouldPass() {
            HotelCreateRequestDTO dto = createDtoWithDescription(null);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        @Test
        @DisplayName("Empty should pass (optional)")
        void empty_shouldPass() {
            HotelCreateRequestDTO dto = createDtoWithDescription("");
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }

        @Test
        @DisplayName("Value exceeding max length (2000) should fail")
        void tooLong_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithDescription("A".repeat(2001));
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("description")));
        }

        @Test
        @DisplayName("Description at max length should pass")
        void maxLength_shouldPass() {
            HotelCreateRequestDTO dto = createDtoWithDescription("A".repeat(2000));
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("Brand field tests")
    class BrandTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  ", "\t", "\n"})
        @DisplayName("Blank values should fail")
        void blank_shouldFail(String invalidBrand) {
            HotelCreateRequestDTO dto = createDtoWithBrand(invalidBrand);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("brand")));
        }

        @Test
        @DisplayName("Value exceeding max length (100) should fail")
        void tooLong_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithBrand("A".repeat(101));
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @ParameterizedTest
        @MethodSource("org.stanchik.hotelApi.dto.request.HotelCreateRequestDTOValidationTest#validBrands")
        @DisplayName("Valid brands should pass")
        void validBrands_shouldPass(String validBrand) {
            HotelCreateRequestDTO dto = createDtoWithBrand(validBrand);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    static Stream<String> validBrands() {
        return Stream.of("Hilton", "Marriott", "Hyatt", "A".repeat(100));
    }

    @Nested
    @DisplayName("Address field tests")
    class AddressTests {

        @Test
        @DisplayName("Null should fail")
        void null_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithAddress(null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("address")));
        }

        @Test
        @DisplayName("Invalid address should fail")
        void invalidAddress_shouldFail() {
            AddressRequestDTO invalidAddress = new AddressRequestDTO(null, "", "", "", "");
            HotelCreateRequestDTO dto = createDtoWithAddress(invalidAddress);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("Contacts field tests")
    class ContactsTests {

        @Test
        @DisplayName("Null should fail")
        void null_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithContacts(null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("contacts")));
        }

        @Test
        @DisplayName("Empty list should fail")
        void empty_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithContacts(List.of());
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("contacts")));
        }

        @Test
        @DisplayName("Invalid contact should fail")
        void invalidContact_shouldFail() {
            List<ContactsRequestDTO> invalidContacts = List.of(
                    new ContactsRequestDTO(null, "", 0)
            );
            HotelCreateRequestDTO dto = createDtoWithContacts(invalidContacts);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("Multiple contacts should pass")
        void multipleContacts_shouldPass() {
            List<ContactsRequestDTO> multipleContacts = List.of(
                    new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+123", 0),
                    new ContactsRequestDTO(ContactMethodTypeEnum.EMAIL, "test@test.com", 1),
                    new ContactsRequestDTO(ContactMethodTypeEnum.WEBSITE, "https://test.com", 2)
            );
            HotelCreateRequestDTO dto = createDtoWithContacts(multipleContacts);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("ArrivalTime field tests")
    class ArrivalTimeTests {

        @Test
        @DisplayName("Null should fail")
        void null_shouldFail() {
            HotelCreateRequestDTO dto = createDtoWithArrivalTime(null);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("arrivalTime")));
        }

        @Test
        @DisplayName("Invalid arrival time should fail")
        void invalidArrivalTime_shouldFail() {
            ArrivalTimeRequestDTO invalidArrival = new ArrivalTimeRequestDTO(null, LocalTime.of(12, 0));
            HotelCreateRequestDTO dto = createDtoWithArrivalTime(invalidArrival);
            var violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("Valid arrival time should pass")
        void validArrivalTime_shouldPass() {
            ArrivalTimeRequestDTO validArrival = new ArrivalTimeRequestDTO(LocalTime.of(15, 0), LocalTime.of(11, 0));
            HotelCreateRequestDTO dto = createDtoWithArrivalTime(validArrival);
            var violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Test
    @DisplayName("Multiple invalid fields should return all violations")
    void multipleInvalidFields_shouldReturnAllViolations() {
        HotelCreateRequestDTO invalid = new HotelCreateRequestDTO(
                "",
                null,
                "",
                null,
                null,
                null
        );
        var violations = validator.validate(invalid);

        assertTrue(violations.size() >= 4);
    }

    @Test
    @DisplayName("All fields optional except required should be validated")
    void allFieldsOptional_shouldBeValidated() {
        HotelCreateRequestDTO dto = createDtoWithName("Valid Name");
        var violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Nested
    @DisplayName("HotelCreateRequestDTO JSON serialization/deserialization tests")
    class HotelCreateJsonTests {

        @Test
        @DisplayName("serializes nested objects correctly")
        void serializes() throws Exception {
            HotelCreateRequestDTO dto = createValidDto();
            JsonNode json = toJson(dto);

            assertAll(
                    () -> assertEquals("DoubleTree by Hilton Minsk", json.get("name").asText()),
                    () -> assertEquals("Hilton", json.get("brand").asText()),
                    () -> assertEquals(9, json.get("address").get("houseNumber").asInt()),
                    () -> assertEquals("Minsk", json.get("address").get("city").asText()),
                    () -> assertEquals("PHONE", json.get("contacts").get(0).get("contactType").asText()),
                    () -> assertEquals("14:00", json.get("arrivalTime").get("checkIn").asText())
            );
        }

        @Test
        @DisplayName("serializes with null description")
        void serializesWithNullDescription() throws Exception {
            HotelCreateRequestDTO dto = createDtoWithDescription(null);
            JsonNode json = toJson(dto);

            assertTrue(json.get("description").isNull());
        }

        @Test
        @DisplayName("deserializes nested objects correctly")
        void deserializes() throws Exception {
            String json = """
                    {
                        "name": "Hotel",
                        "description": "Desc",
                        "brand": "Hilton",
                        "address": {
                            "houseNumber": 9,
                            "street": "Street",
                            "city": "Minsk",
                            "country": "Belarus",
                            "postCode": "220004"
                        },
                        "contacts": [
                            {
                                "contactType": "PHONE",
                                "contactValue": "+375",
                                "displayOrder": 0
                            }
                        ],
                        "arrivalTime": {
                            "checkIn": "14:00",
                            "checkOut": "12:00"
                        }
                    }
                    """;

            HotelCreateRequestDTO dto = fromString(json, HotelCreateRequestDTO.class);

            assertAll(
                    () -> assertEquals("Hotel", dto.name()),
                    () -> assertEquals("Desc", dto.description()),
                    () -> assertEquals("Hilton", dto.brand()),
                    () -> assertEquals("Minsk", dto.address().city()),
                    () -> assertEquals(1, dto.contacts().size()),
                    () -> assertEquals(ContactMethodTypeEnum.PHONE, dto.contacts().get(0).contactType()),
                    () -> assertEquals(LocalTime.of(14, 0), dto.arrivalTime().checkIn())
            );
        }

        @Test
        @DisplayName("deserializes with missing optional fields")
        void deserializesWithMissingOptionalFields() throws Exception {
            String json = """
                    {
                        "name": "Hotel",
                        "brand": "Hilton",
                        "address": {
                            "houseNumber": 9,
                            "street": "Street",
                            "city": "Minsk",
                            "country": "Belarus",
                            "postCode": "220004"
                        },
                        "contacts": [
                            {
                                "contactType": "PHONE",
                                "contactValue": "+375"
                            }
                        ],
                        "arrivalTime": {
                            "checkIn": "14:00"
                        }
                    }
                    """;

            HotelCreateRequestDTO dto = fromString(json, HotelCreateRequestDTO.class);

            assertAll(
                    () -> assertEquals("Hotel", dto.name()),
                    () -> assertNull(dto.description()),
                    () -> assertNull(dto.contacts().get(0).displayOrder()),
                    () -> assertNull(dto.arrivalTime().checkOut())
            );
        }

        @Test
        @DisplayName("roundtrip serialization/deserialization preserves data")
        void roundtripPreservesData() throws Exception {
            HotelCreateRequestDTO original = createValidDto();

            HotelCreateRequestDTO deserialized = roundTrip(original, HotelCreateRequestDTO.class);

            assertEquals(original, deserialized);
        }
    }
}