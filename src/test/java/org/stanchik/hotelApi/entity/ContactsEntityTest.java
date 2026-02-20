package org.stanchik.hotelApi.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Contacts entity tests")
class ContactsEntityTest {

    private Contacts.ContactsBuilder contactsBuilder;

    @BeforeEach
    void setUp() {
        contactsBuilder = Contacts.builder()
                .contactType(ContactMethodTypeEnum.PHONE)
                .contactValue("+375 17 309-80-00")
                .displayOrder(0);
    }

    private Contacts createDefaultContacts() {
        return contactsBuilder.build();
    }

    private Contacts createContactsWithId(Long id) {
        return contactsBuilder.id(id).build();
    }

    private Contacts createContactsWithHotel(Hotel hotel) {
        return contactsBuilder.hotel(hotel).build();
    }

    private Contacts createContacts(ContactMethodTypeEnum type, String value, Integer displayOrder) {
        return Contacts.builder()
                .contactType(type)
                .contactValue(value)
                .displayOrder(displayOrder)
                .build();
    }

    @Test
    @DisplayName("Create entity with builder")
    void createEntity_withBuilder_shouldSetAllFields() {
        Contacts contacts = createDefaultContacts();

        assertAll(
                () -> assertNotNull(contacts),
                () -> assertNull(contacts.getId()),
                () -> assertNull(contacts.getHotel()),
                () -> assertEquals(ContactMethodTypeEnum.PHONE, contacts.getContactType()),
                () -> assertEquals("+375 17 309-80-00", contacts.getContactValue()),
                () -> assertEquals(0, contacts.getDisplayOrder())
        );
    }

    @Test
    @DisplayName("Create entity with all fields including id and hotel")
    void createEntity_withAllFields_shouldSetIdAndHotel() {
        Hotel hotel = Hotel.builder().id(1L).build();

        Contacts contacts = contactsBuilder
                .id(100L)
                .hotel(hotel)
                .build();

        assertAll(
                () -> assertEquals(100L, contacts.getId()),
                () -> assertEquals(hotel, contacts.getHotel())
        );
    }

    @Test
    @DisplayName("Create entity with all enum types")
    void createEntity_withAllEnumTypes_shouldWork() {
        for (ContactMethodTypeEnum type : ContactMethodTypeEnum.values()) {
            Contacts contacts = createContacts(type, "value", 0);
            assertEquals(type, contacts.getContactType());
        }
    }

    @Test
    @DisplayName("Default displayOrder should be 0")
    void defaultDisplayOrder_shouldBeZero() {
        Contacts contacts = Contacts.builder()
                .contactType(ContactMethodTypeEnum.PHONE)
                .contactValue("value")
                .build();

        assertEquals(0, contacts.getDisplayOrder());
    }

    @Nested
    @DisplayName("Field mutation tests")
    class FieldMutationTests {

        @Test
        @DisplayName("Should modify ID")
        void shouldModifyId() {
            Contacts contacts = createDefaultContacts();
            contacts.setId(100L);
            assertEquals(100L, contacts.getId());
        }

        @Test
        @DisplayName("Should modify contact type")
        void shouldModifyContactType() {
            Contacts contacts = createDefaultContacts();
            contacts.setContactType(ContactMethodTypeEnum.EMAIL);
            assertEquals(ContactMethodTypeEnum.EMAIL, contacts.getContactType());
        }

        @Test
        @DisplayName("Should modify contact value")
        void shouldModifyContactValue() {
            Contacts contacts = createDefaultContacts();
            contacts.setContactValue("new value");
            assertEquals("new value", contacts.getContactValue());
        }

        @Test
        @DisplayName("Should modify display order")
        void shouldModifyDisplayOrder() {
            Contacts contacts = createDefaultContacts();
            contacts.setDisplayOrder(5);
            assertEquals(5, contacts.getDisplayOrder());
        }

        @Test
        @DisplayName("Should modify multiple fields")
        void shouldModifyMultipleFields() {
            Contacts contacts = createDefaultContacts();
            Hotel hotel = Hotel.builder().id(1L).build();

            contacts.setId(999L);
            contacts.setHotel(hotel);
            contacts.setContactType(ContactMethodTypeEnum.EMAIL);
            contacts.setContactValue("new@email.com");
            contacts.setDisplayOrder(10);

            assertAll(
                    () -> assertEquals(999L, contacts.getId()),
                    () -> assertEquals(hotel, contacts.getHotel()),
                    () -> assertEquals(ContactMethodTypeEnum.EMAIL, contacts.getContactType()),
                    () -> assertEquals("new@email.com", contacts.getContactValue()),
                    () -> assertEquals(10, contacts.getDisplayOrder())
            );
        }
    }

    @Nested
    @DisplayName("ContactValue field edge cases")
    class ContactValueEdgeCasesTests {

        @Test
        @DisplayName("Should handle long string")
        void shouldHandleLongString() {
            Contacts contacts = createDefaultContacts();
            String longValue = "A".repeat(255);
            contacts.setContactValue(longValue);
            assertEquals(longValue, contacts.getContactValue());
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "+375 17 309-80-00",
                "test@email.com",
                "@telegram",
                "https://website.com",
                "123-456-789",
                "",
                " "
        })
        @DisplayName("Should handle various contact value formats")
        void shouldHandleVariousFormats(String value) {
            Contacts contacts = createDefaultContacts();
            contacts.setContactValue(value);
            assertEquals(value, contacts.getContactValue());
        }

        @Test
        @DisplayName("Should handle null value")
        void shouldHandleNullValue() {
            Contacts contacts = createDefaultContacts();
            contacts.setContactValue(null);
            assertNull(contacts.getContactValue());
        }
    }

    @Nested
    @DisplayName("DisplayOrder field edge cases")
    class DisplayOrderEdgeCasesTests {

        @Test
        @DisplayName("Should handle positive numbers")
        void shouldHandlePositiveNumbers() {
            Contacts contacts = createDefaultContacts();
            contacts.setDisplayOrder(10);
            assertEquals(10, contacts.getDisplayOrder());

            contacts.setDisplayOrder(1000);
            assertEquals(1000, contacts.getDisplayOrder());
        }

        @Test
        @DisplayName("Should handle negative numbers")
        void shouldHandleNegativeNumbers() {
            Contacts contacts = createDefaultContacts();
            contacts.setDisplayOrder(-5);
            assertEquals(-5, contacts.getDisplayOrder());

            contacts.setDisplayOrder(-100);
            assertEquals(-100, contacts.getDisplayOrder());
        }

        @Test
        @DisplayName("Should handle zero")
        void shouldHandleZero() {
            Contacts contacts = createDefaultContacts();
            contacts.setDisplayOrder(0);
            assertEquals(0, contacts.getDisplayOrder());
        }

        @Test
        @DisplayName("Should handle null")
        void shouldHandleNull() {
            Contacts contacts = createDefaultContacts();
            contacts.setDisplayOrder(null);
            assertNull(contacts.getDisplayOrder());
        }
    }

    @Nested
    @DisplayName("Hotel relationship tests")
    class HotelRelationshipTests {

        @Test
        @DisplayName("Should set and get hotel")
        void shouldSetAndGetHotel() {
            Contacts contacts = createDefaultContacts();
            Hotel hotel = Hotel.builder().id(1L).build();

            contacts.setHotel(hotel);

            assertEquals(hotel, contacts.getHotel());
        }

        @Test
        @DisplayName("Should set hotel to null")
        void shouldSetHotelToNull() {
            Contacts contacts = createDefaultContacts();
            Hotel hotel = Hotel.builder().id(1L).build();

            contacts.setHotel(hotel);
            contacts.setHotel(null);

            assertNull(contacts.getHotel());
        }

        @Test
        @DisplayName("Bidirectional relationship should work")
        void bidirectionalRelationship_shouldWork() {
            Hotel hotel = Hotel.builder()
                    .name("Test Hotel")
                    .build();

            Contacts contacts = createContactsWithHotel(hotel);
            hotel.setContacts(List.of(contacts));

            assertAll(
                    () -> assertEquals(hotel, contacts.getHotel()),
                    () -> assertTrue(hotel.getContacts().contains(contacts))
            );
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal entities should have same hashcode")
        void equalEntities_shouldHaveSameHashcode() {
            Contacts contacts1 = createDefaultContacts();
            Contacts contacts2 = createDefaultContacts();
            Contacts contacts3 = createContacts(ContactMethodTypeEnum.EMAIL, "email@test.com", 0);

            assertAll(
                    () -> assertEquals(contacts1, contacts2),
                    () -> assertEquals(contacts1.hashCode(), contacts2.hashCode()),
                    () -> assertNotEquals(contacts1, contacts3),
                    () -> assertNotEquals(contacts1.hashCode(), contacts3.hashCode())
            );
        }

        @Test
        @DisplayName("Should be equal with same id")
        void shouldBeEqualWithSameId() {
            Contacts contacts1 = createContactsWithId(1L);
            Contacts contacts2 = createContactsWithId(1L);

            assertEquals(contacts1, contacts2);
        }

        @Test
        @DisplayName("Should not be equal with different ids")
        void shouldNotBeEqualWithDifferentIds() {
            Contacts contacts1 = createContactsWithId(1L);
            Contacts contacts2 = createContactsWithId(2L);

            assertNotEquals(contacts1, contacts2);
        }

        @Test
        @DisplayName("Can equal method should work")
        void canEqual_shouldWork() {
            Contacts contacts = createDefaultContacts();

            assertAll(
                    () -> assertTrue(contacts.canEqual(createDefaultContacts())),
                    () -> assertFalse(contacts.canEqual(new Object()))
            );
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        Hotel hotel = Hotel.builder().id(1L).build();

        Contacts contacts = contactsBuilder
                .id(1L)
                .hotel(hotel)
                .build();

        String toString = contacts.toString();

        assertAll(
                () -> assertTrue(toString.contains("id=1")),
                () -> assertTrue(toString.contains("contactType=PHONE")),
                () -> assertTrue(toString.contains("contactValue=+375 17 309-80-00")),
                () -> assertTrue(toString.contains("displayOrder=0"))
        );
    }

    @Nested
    @DisplayName("Builder tests")
    class BuilderTests {

        @Test
        @DisplayName("Builder should create entity with minimal fields")
        void builder_withMinimalFields_shouldCreateEntity() {
            Contacts contacts = Contacts.builder()
                    .contactType(ContactMethodTypeEnum.PHONE)
                    .contactValue("+123456789")
                    .build();

            assertAll(
                    () -> assertNotNull(contacts),
                    () -> assertEquals(ContactMethodTypeEnum.PHONE, contacts.getContactType()),
                    () -> assertEquals("+123456789", contacts.getContactValue()),
                    () -> assertEquals(0, contacts.getDisplayOrder()),
                    () -> assertNull(contacts.getId()),
                    () -> assertNull(contacts.getHotel())
            );
        }

        @Test
        @DisplayName("Builder should create entity with all fields")
        void builder_withAllFields_shouldCreateEntity() {
            Hotel hotel = Hotel.builder().id(1L).build();

            Contacts contacts = Contacts.builder()
                    .id(100L)
                    .hotel(hotel)
                    .contactType(ContactMethodTypeEnum.EMAIL)
                    .contactValue("test@email.com")
                    .displayOrder(5)
                    .build();

            assertAll(
                    () -> assertEquals(100L, contacts.getId()),
                    () -> assertEquals(hotel, contacts.getHotel()),
                    () -> assertEquals(ContactMethodTypeEnum.EMAIL, contacts.getContactType()),
                    () -> assertEquals("test@email.com", contacts.getContactValue()),
                    () -> assertEquals(5, contacts.getDisplayOrder())
            );
        }

        @Test
        @DisplayName("Builder should allow chaining")
        void builder_shouldAllowChaining() {
            Hotel hotel = Hotel.builder().id(1L).build();

            Contacts contacts = Contacts.builder()
                    .id(100L)
                    .hotel(hotel)
                    .contactType(ContactMethodTypeEnum.EMAIL)
                    .contactValue("test@email.com")
                    .displayOrder(5)
                    .build();

            Contacts sameContacts = contacts.toBuilder().build();

            assertEquals(contacts, sameContacts);
        }
    }
}