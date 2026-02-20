package org.stanchik.hotelApi.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Address entity tests")
class AddressEntityTest {

    private Address.AddressBuilder addressBuilder;
    private Address address;

    @BeforeEach
    void setUp() {
        addressBuilder = Address.builder()
                .houseNumber(9)
                .street("Pobediteley Avenue")
                .city("Minsk")
                .country("Belarus")
                .postCode("220004");

        address = createAddress();
    }

    private Address createAddress() {
        return addressBuilder.build();
    }

    private Address createAddressWithId(Long id) {
        return addressBuilder.id(id).build();
    }

    private Address createCustomAddress(Integer houseNumber, String street, String city, String country, String postCode) {
        return Address.builder()
                .houseNumber(houseNumber)
                .street(street)
                .city(city)
                .country(country)
                .postCode(postCode)
                .build();
    }

    @Test
    @DisplayName("Create entity with builder")
    void createEntity_withBuilder_shouldSetAllFields() {

        assertAll(
                () -> assertNotNull(address),
                () -> assertNull(address.getId()),
                () -> assertEquals(9, address.getHouseNumber()),
                () -> assertEquals("Pobediteley Avenue", address.getStreet()),
                () -> assertEquals("Minsk", address.getCity()),
                () -> assertEquals("Belarus", address.getCountry()),
                () -> assertEquals("220004", address.getPostCode())
        );
    }

    @Nested
    @DisplayName("Field mutation tests")
    class FieldMutationTests {

        @Test
        @DisplayName("Should modify ID")
        void shouldModifyId() {
            address.setId(100L);
            assertEquals(100L, address.getId());
        }

        @Test
        @DisplayName("Should modify house number")
        void shouldModifyHouseNumber() {
            address.setHouseNumber(15);
            assertEquals(15, address.getHouseNumber());
        }

        @ParameterizedTest
        @ValueSource(strings = {"Main St", "Победы", "123 Street"})
        @DisplayName("Should modify street")
        void shouldModifyStreet(String newStreet) {
            address.setStreet(newStreet);
            assertEquals(newStreet, address.getStreet());
        }

        @ParameterizedTest
        @ValueSource(strings = {"Moscow", "New York", "Paris"})
        @DisplayName("Should modify city")
        void shouldModifyCity(String newCity) {
            address.setCity(newCity);
            assertEquals(newCity, address.getCity());
        }

        @Test
        @DisplayName("Should modify multiple fields")
        void shouldModifyMultipleFields() {
            address.setId(999L);
            address.setHouseNumber(42);
            address.setStreet("New Street");
            address.setCity("New City");
            address.setCountry("New Country");
            address.setPostCode("999999");

            assertAll(
                    () -> assertEquals(999L, address.getId()),
                    () -> assertEquals(42, address.getHouseNumber()),
                    () -> assertEquals("New Street", address.getStreet()),
                    () -> assertEquals("New City", address.getCity()),
                    () -> assertEquals("New Country", address.getCountry()),
                    () -> assertEquals("999999", address.getPostCode())
            );
        }
    }

    @Nested
    @DisplayName("Builder variations tests")
    class BuilderVariationsTests {

        @Test
        @DisplayName("Should create address with ID")
        void shouldCreateAddressWithId() {
            Address address = createAddressWithId(100L);
            assertEquals(100L, address.getId());
        }

        @Test
        @DisplayName("Should create custom address")
        void shouldCreateCustomAddress() {
            Address address = createCustomAddress(10, "Broadway", "NYC", "USA", "10001");

            assertAll(
                    () -> assertEquals(10, address.getHouseNumber()),
                    () -> assertEquals("Broadway", address.getStreet()),
                    () -> assertEquals("NYC", address.getCity()),
                    () -> assertEquals("USA", address.getCountry()),
                    () -> assertEquals("10001", address.getPostCode())
            );
        }
    }

    @Nested
    @DisplayName("Relationship tests")
    class RelationshipTests {

        @Test
        @DisplayName("Address can be linked to Hotel")
        void address_canBeLinkedToHotel() {
            Hotel hotel = Hotel.builder()
                    .name("Test Hotel")
                    .address(address)
                    .build();

            assertAll(
                    () -> assertNotNull(hotel.getAddress()),
                    () -> assertEquals(address, hotel.getAddress()),
                    () -> assertEquals("Test Hotel", hotel.getName())
            );
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal entities should have same hashcode")
        void equalEntities_shouldHaveSameHashcode() {
            Address address1 = createAddress();
            Address address2 = createAddress();
            Address address3 = createCustomAddress(10, "Different", "Different", "Different", "000000");

            assertAll(
                    () -> assertEquals(address1, address2),
                    () -> assertEquals(address1.hashCode(), address2.hashCode()),
                    () -> assertNotEquals(address1, address3),
                    () -> assertNotEquals(address1.hashCode(), address3.hashCode())
            );
        }

        @Test
        @DisplayName("Can equal method should work")
        void canEqual_shouldWork() {
            assertAll(
                    () -> assertTrue(address.canEqual(createAddress())),
                    () -> assertFalse(address.canEqual(new Object()))
            );
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        Address address = createAddressWithId(1L);

        String toString = address.toString();

        assertAll(
                () -> assertTrue(toString.contains("id=1")),
                () -> assertTrue(toString.contains("houseNumber=9")),
                () -> assertTrue(toString.contains("street=Pobediteley Avenue")),
                () -> assertTrue(toString.contains("city=Minsk")),
                () -> assertTrue(toString.contains("country=Belarus")),
                () -> assertTrue(toString.contains("postCode=220004"))
        );
    }
}