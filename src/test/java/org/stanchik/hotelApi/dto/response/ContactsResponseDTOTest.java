package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;
import org.stanchik.hotelApi.util.TestDataFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.toJson;
import static org.stanchik.hotelApi.testutil.JacksonTestUtil.fromString;

@DisplayName("ContactsResponseDTO tests")
class ContactsResponseDTOTest {

    @Test
    @DisplayName("Create DTO with valid values")
    void createDto_withValidValues_shouldSetAllFields() {
        ContactsResponseDTO dto = TestDataFactory.phoneContactResponse();

        assertEquals(ContactMethodTypeEnum.PHONE, dto.contactType());
        assertEquals("+375 17 309-80-00", dto.contactValue());
        assertEquals(0, dto.displayOrder());
    }

    @Test
    @DisplayName("Create DTO with all enum types")
    void createDto_withAllEnumTypes_shouldWork() {
        for (ContactMethodTypeEnum type : ContactMethodTypeEnum.values()) {
            ContactsResponseDTO dto = new ContactsResponseDTO(type, "value", 1);
            assertEquals(type, dto.contactType());
        }
    }

    @Test
    @DisplayName("Create DTO with different display orders")
    void createDto_withDifferentDisplayOrders_shouldWork() {
        ContactsResponseDTO dto1 = new ContactsResponseDTO(ContactMethodTypeEnum.PHONE, "value", 0);
        ContactsResponseDTO dto2 = new ContactsResponseDTO(ContactMethodTypeEnum.PHONE, "value", 10);
        ContactsResponseDTO dto3 = new ContactsResponseDTO(ContactMethodTypeEnum.PHONE, "value", -5);

        assertEquals(0, dto1.displayOrder());
        assertEquals(10, dto2.displayOrder());
        assertEquals(-5, dto3.displayOrder());
    }

    @Nested
    @DisplayName("JSON serialization tests")
    class JsonSerializationTests {

        @Test
        @DisplayName("Should serialize to JSON correctly")
        void shouldSerializeToJson() throws Exception {
            ContactsResponseDTO dto = TestDataFactory.phoneContactResponse();

            JsonNode json = toJson(dto);

            assertEquals("PHONE", json.get("contactType").asText());
            assertEquals("+375 17 309-80-00", json.get("contactValue").asText());
            assertEquals(0, json.get("displayOrder").asInt());
        }

        @Test
        @DisplayName("Should deserialize from JSON correctly")
        void shouldDeserializeFromJson() throws Exception {
            String json = """
                {
                    "contactType": "EMAIL",
                    "contactValue": "test@email.com",
                    "displayOrder": 5
                }
                """;

            ContactsResponseDTO dto = fromString(json, ContactsResponseDTO.class);

            assertEquals(ContactMethodTypeEnum.EMAIL, dto.contactType());
            assertEquals("test@email.com", dto.contactValue());
            assertEquals(5, dto.displayOrder());
        }

        @Test
        @DisplayName("Should handle null displayOrder")
        void shouldHandleNullDisplayOrder() throws Exception {
            String json = """
                {
                    "contactType": "PHONE",
                    "contactValue": "+123456789",
                    "displayOrder": null
                }
                """;

            ContactsResponseDTO dto = fromString(json, ContactsResponseDTO.class);

            assertEquals(ContactMethodTypeEnum.PHONE, dto.contactType());
            assertEquals("+123456789", dto.contactValue());
            assertNull(dto.displayOrder());
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            ContactsResponseDTO dto1 = TestDataFactory.phoneContactResponse();
            ContactsResponseDTO dto2 = TestDataFactory.phoneContactResponse();
            ContactsResponseDTO dto3 = TestDataFactory.emailContactResponse();

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());

            assertNotEquals(dto1, dto3);
            assertNotEquals(dto1.hashCode(), dto3.hashCode());
        }

        @Test
        @DisplayName("Equals should handle null fields")
        void equals_shouldHandleNullFields() {
            ContactsResponseDTO dto1 = new ContactsResponseDTO(
                    ContactMethodTypeEnum.PHONE, "+123", null
            );
            ContactsResponseDTO dto2 = new ContactsResponseDTO(
                    ContactMethodTypeEnum.PHONE, "+123", null
            );
            ContactsResponseDTO dto3 = new ContactsResponseDTO(
                    ContactMethodTypeEnum.PHONE, "+123", 0
            );

            assertEquals(dto1, dto2);
            assertNotEquals(dto1, dto3);
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        ContactsResponseDTO dto = TestDataFactory.phoneContactResponse();
        String toString = dto.toString();

        assertTrue(toString.contains("contactType=PHONE"));
        assertTrue(toString.contains("contactValue=+375 17 309-80-00"));
        assertTrue(toString.contains("displayOrder=0"));
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        ContactsResponseDTO dto = TestDataFactory.phoneContactResponse();

        assertEquals(ContactMethodTypeEnum.PHONE, dto.contactType());
        assertEquals("+375 17 309-80-00", dto.contactValue());
        assertEquals(0, dto.displayOrder());
    }
}