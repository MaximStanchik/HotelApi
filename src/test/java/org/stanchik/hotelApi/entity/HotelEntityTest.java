package org.stanchik.hotelApi.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Hotel entity tests")
class HotelEntityTest {

    private Hotel.HotelBuilder hotelBuilder;
    private Address address;
    private List<Contacts> contacts;
    private ArrivalTime arrivalTime;

    @BeforeEach
    void setUp() {
        address = Address.builder()
                .houseNumber(9)
                .street("Pobediteley Avenue")
                .city("Minsk")
                .country("Belarus")
                .postCode("220004")
                .build();

        contacts = new ArrayList<>();
        contacts.add(Contacts.builder()
                .contactType(ContactMethodTypeEnum.PHONE)
                .contactValue("+375 17 309-80-00")
                .displayOrder(0)
                .build());
        contacts.add(Contacts.builder()
                .contactType(ContactMethodTypeEnum.EMAIL)
                .contactValue("doubletreeminsk.info@hilton.com")
                .displayOrder(1)
                .build());

        arrivalTime = ArrivalTime.builder()
                .checkIn(LocalTime.of(14, 0))
                .checkOut(LocalTime.of(12, 0))
                .build();

        hotelBuilder = Hotel.builder()
                .name("DoubleTree by Hilton Minsk")
                .brand("Hilton")
                .description("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...")
                .address(address)
                .contacts(new ArrayList<>(contacts)) // Копируем список
                .arrivalTime(arrivalTime)
                .amenities(new ArrayList<>());
    }

    private Hotel createDefaultHotel() {
        return hotelBuilder.build();
    }

    private Hotel createHotelWithId(Long id) {
        return hotelBuilder.id(id).build();
    }

    private Hotel createMinimalHotel(String name, String brand) {
        return Hotel.builder()
                .name(name)
                .brand(brand)
                .contacts(new ArrayList<>())
                .amenities(new ArrayList<>())
                .build();
    }

    private Hotel createHotelWithAmenities(List<String> amenities) {
        return hotelBuilder.amenities(new ArrayList<>(amenities)).build();
    }

    @Test
    @DisplayName("Create entity with builder")
    void createEntity_withBuilder_shouldSetAllFields() {
        Hotel hotel = createDefaultHotel();

        assertAll(
                () -> assertNotNull(hotel),
                () -> assertNull(hotel.getId()),
                () -> assertEquals("DoubleTree by Hilton Minsk", hotel.getName()),
                () -> assertEquals("Hilton", hotel.getBrand()),
                () -> assertEquals("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...", hotel.getDescription()),
                () -> assertEquals(address, hotel.getAddress()),
                () -> assertEquals(contacts.size(), hotel.getContacts().size()),
                () -> assertEquals(arrivalTime, hotel.getArrivalTime()),
                () -> assertNotNull(hotel.getAmenities()),
                () -> assertTrue(hotel.getAmenities().isEmpty())
        );
    }

    @Test
    @DisplayName("Create entity with amenities")
    void createEntity_withAmenities_shouldSetAmenities() {
        List<String> amenities = List.of("Free WiFi", "Parking", "Pool");
        Hotel hotel = createHotelWithAmenities(amenities);

        List<String> hotelAmenities = hotel.getAmenities();

        assertAll(
                () -> assertEquals(amenities, hotelAmenities),
                () -> assertEquals(3, hotelAmenities.size()),
                () -> assertTrue(hotelAmenities.contains("Free WiFi"))
        );
    }

    @Test
    @DisplayName("Create entity with null description")
    void createEntity_withNullDescription_shouldSetDescriptionNull() {
        Hotel hotel = hotelBuilder
                .description(null)
                .build();

        assertNull(hotel.getDescription());
    }

    @Test
    @DisplayName("Create entity with empty contacts")
    void createEntity_withEmptyContacts_shouldSetEmptyList() {
        Hotel hotel = hotelBuilder
                .contacts(new ArrayList<>())
                .build();

        List<Contacts> hotelContacts = hotel.getContacts();
        assertAll(
                () -> assertNotNull(hotelContacts),
                () -> assertTrue(hotelContacts.isEmpty())
        );
    }

    @Nested
    @DisplayName("Field mutation tests")
    class FieldMutationTests {

        @Test
        @DisplayName("Should modify ID")
        void shouldModifyId() {
            Hotel hotel = createDefaultHotel();
            hotel.setId(100L);
            assertEquals(100L, hotel.getId());
        }

        @Test
        @DisplayName("Should modify name")
        void shouldModifyName() {
            Hotel hotel = createDefaultHotel();
            hotel.setName("New Hotel Name");
            assertEquals("New Hotel Name", hotel.getName());
        }

        @Test
        @DisplayName("Should modify brand")
        void shouldModifyBrand() {
            Hotel hotel = createDefaultHotel();
            hotel.setBrand("Marriott");
            assertEquals("Marriott", hotel.getBrand());
        }

        @Test
        @DisplayName("Should modify description")
        void shouldModifyDescription() {
            Hotel hotel = createDefaultHotel();
            hotel.setDescription("New description");
            assertEquals("New description", hotel.getDescription());
        }

        @Test
        @DisplayName("Should set description to null")
        void shouldSetDescriptionToNull() {
            Hotel hotel = createDefaultHotel();
            hotel.setDescription(null);
            assertNull(hotel.getDescription());
        }

        @Test
        @DisplayName("Should modify multiple fields")
        void shouldModifyMultipleFields() {
            Hotel hotel = createDefaultHotel();
            Address newAddress = Address.builder().houseNumber(100).build();

            hotel.setId(999L);
            hotel.setName("New Name");
            hotel.setBrand("New Brand");
            hotel.setDescription("New Description");
            hotel.setAddress(newAddress);

            assertAll(
                    () -> assertEquals(999L, hotel.getId()),
                    () -> assertEquals("New Name", hotel.getName()),
                    () -> assertEquals("New Brand", hotel.getBrand()),
                    () -> assertEquals("New Description", hotel.getDescription()),
                    () -> assertEquals(newAddress, hotel.getAddress())
            );
        }
    }

    @Nested
    @DisplayName("Address relationship tests")
    class AddressRelationshipTests {

        @Test
        @DisplayName("Should set and get address")
        void shouldSetAndGetAddress() {
            Hotel hotel = createDefaultHotel();
            Address newAddress = Address.builder()
                    .houseNumber(10)
                    .street("New Street")
                    .build();

            hotel.setAddress(newAddress);

            assertEquals(newAddress, hotel.getAddress());
        }

        @Test
        @DisplayName("Should set address to null")
        void shouldSetAddressToNull() {
            Hotel hotel = createDefaultHotel();
            hotel.setAddress(null);

            assertNull(hotel.getAddress());
        }
    }

    @Nested
    @DisplayName("Contacts relationship tests")
    class ContactsRelationshipTests {

        @Test
        @DisplayName("Should set and get contacts")
        void shouldSetAndGetContacts() {
            Hotel hotel = createDefaultHotel();
            List<Contacts> newContacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.WHATSAPP).contactValue("+123").build()
            );

            hotel.setContacts(newContacts);

            assertEquals(newContacts, hotel.getContacts());
        }

        @Test
        @DisplayName("Should add contact to list")
        void shouldAddContact() {
            Hotel hotel = createDefaultHotel();
            int originalSize = hotel.getContacts().size();

            Contacts newContact = Contacts.builder()
                    .contactType(ContactMethodTypeEnum.WHATSAPP)
                    .contactValue("+123456789")
                    .build();

            hotel.getContacts().add(newContact);
            newContact.setHotel(hotel);

            assertAll(
                    () -> assertEquals(originalSize + 1, hotel.getContacts().size()),
                    () -> assertTrue(hotel.getContacts().contains(newContact)),
                    () -> assertEquals(hotel, newContact.getHotel())
            );
        }

        @Test
        @DisplayName("Should remove contact from list")
        void shouldRemoveContact() {
            Hotel hotel = createDefaultHotel();
            List<Contacts> hotelContacts = hotel.getContacts();
            int originalSize = hotelContacts.size();

            Contacts contactToRemove = hotelContacts.get(0);
            hotelContacts.remove(contactToRemove);
            contactToRemove.setHotel(null);

            assertAll(
                    () -> assertEquals(originalSize - 1, hotelContacts.size()), // ИСПРАВЛЕНО
                    () -> assertFalse(hotelContacts.contains(contactToRemove)),
                    () -> assertNull(contactToRemove.getHotel()) // ИСПРАВЛЕНО
            );
        }

        @Test
        @DisplayName("Should set contacts to empty list")
        void shouldSetContactsToEmpty() {
            Hotel hotel = createDefaultHotel();
            hotel.setContacts(new ArrayList<>());

            assertAll(
                    () -> assertNotNull(hotel.getContacts()),
                    () -> assertTrue(hotel.getContacts().isEmpty())
            );
        }
    }

    @Nested
    @DisplayName("ArrivalTime relationship tests")
    class ArrivalTimeRelationshipTests {

        @Test
        @DisplayName("Should set and get arrival time")
        void shouldSetAndGetArrivalTime() {
            Hotel hotel = createDefaultHotel(); // Создаем в тесте
            ArrivalTime newArrivalTime = ArrivalTime.builder()
                    .checkIn(LocalTime.of(15, 0))
                    .build();

            hotel.setArrivalTime(newArrivalTime);

            assertEquals(newArrivalTime, hotel.getArrivalTime());
        }

        @Test
        @DisplayName("Should set arrival time to null")
        void shouldSetArrivalTimeToNull() {
            Hotel hotel = createDefaultHotel(); // Создаем в тесте
            hotel.setArrivalTime(null);

            assertNull(hotel.getArrivalTime());
        }
    }

    @Nested
    @DisplayName("Amenities field tests")
    class AmenitiesTests {

        @Test
        @DisplayName("Should set and get amenities")
        void shouldSetAndGetAmenities() {
            Hotel hotel = createDefaultHotel();
            List<String> newAmenities = List.of("WiFi", "Parking", "Pool");

            hotel.setAmenities(new ArrayList<>(newAmenities));

            assertEquals(newAmenities, hotel.getAmenities());
        }

        @Test
        @DisplayName("Should add amenity to list")
        void shouldAddAmenity() {
            Hotel hotel = createDefaultHotel();
            List<String> hotelAmenities = hotel.getAmenities();

            hotelAmenities.add("Free WiFi");
            hotelAmenities.add("Parking");

            assertAll(
                    () -> assertEquals(2, hotelAmenities.size()),
                    () -> assertTrue(hotelAmenities.contains("Free WiFi")),
                    () -> assertTrue(hotelAmenities.contains("Parking"))
            );
        }

        @Test
        @DisplayName("Should remove amenity from list")
        void shouldRemoveAmenity() {
            List<String> amenities = new ArrayList<>(List.of("WiFi", "Parking", "Pool"));
            Hotel hotel = hotelBuilder
                    .amenities(amenities)
                    .build();

            List<String> hotelAmenities = hotel.getAmenities();
            hotelAmenities.remove("Parking");

            assertAll(
                    () -> assertEquals(2, hotelAmenities.size()),
                    () -> assertFalse(hotelAmenities.contains("Parking"))
            );
        }

        @Test
        @DisplayName("Should set amenities to empty list")
        void shouldSetAmenitiesToEmpty() {
            Hotel hotel = createDefaultHotel();
            hotel.setAmenities(new ArrayList<>());

            assertAll(
                    () -> assertNotNull(hotel.getAmenities()),
                    () -> assertTrue(hotel.getAmenities().isEmpty())
            );
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal entities should have same hashcode")
        void equalEntities_shouldHaveSameHashcode() {
            Hotel hotel1 = createDefaultHotel();
            Hotel hotel2 = createDefaultHotel();
            Hotel hotel3 = hotelBuilder
                    .name("Different Hotel")
                    .build();

            assertAll(
                    () -> assertEquals(hotel1, hotel2),
                    () -> assertEquals(hotel1.hashCode(), hotel2.hashCode()),
                    () -> assertNotEquals(hotel1, hotel3),
                    () -> assertNotEquals(hotel1.hashCode(), hotel3.hashCode())
            );
        }

        @Test
        @DisplayName("Should be equal with same id")
        void shouldBeEqualWithSameId() {
            Hotel hotel1 = createHotelWithId(1L);
            Hotel hotel2 = createHotelWithId(1L);

            assertEquals(hotel1, hotel2);
        }

        @Test
        @DisplayName("Should not be equal with different ids")
        void shouldNotBeEqualWithDifferentIds() {
            Hotel hotel1 = createHotelWithId(1L);
            Hotel hotel2 = createHotelWithId(2L);

            assertNotEquals(hotel1, hotel2);
        }

        @Test
        @DisplayName("Can equal method should work")
        void canEqual_shouldWork() {
            Hotel hotel = createDefaultHotel();

            assertAll(
                    () -> assertTrue(hotel.canEqual(createDefaultHotel())),
                    () -> assertFalse(hotel.canEqual(new Object()))
            );
        }
    }

    @Test
    @DisplayName("ToString should contain main fields")
    void toString_shouldContainMainFields() {
        Hotel hotel = createHotelWithId(1L);

        String toString = hotel.toString();

        assertAll(
                () -> assertTrue(toString.contains("id=1")),
                () -> assertTrue(toString.contains("name=DoubleTree by Hilton Minsk")),
                () -> assertTrue(toString.contains("brand=Hilton"))
        );
    }

    @Nested
    @DisplayName("Builder tests")
    class BuilderTests {

        @Test
        @DisplayName("Builder should create entity with minimal fields")
        void builder_withMinimalFields_shouldCreateEntity() {
            Hotel hotel = createMinimalHotel("Minimal Hotel", "Minimal Brand");

            assertAll(
                    () -> assertNotNull(hotel),
                    () -> assertEquals("Minimal Hotel", hotel.getName()),
                    () -> assertEquals("Minimal Brand", hotel.getBrand()),
                    () -> assertNull(hotel.getDescription()),
                    () -> assertNull(hotel.getAddress()),
                    () -> assertNotNull(hotel.getContacts()),
                    () -> assertTrue(hotel.getContacts().isEmpty()),
                    () -> assertNull(hotel.getArrivalTime()),
                    () -> assertNotNull(hotel.getAmenities()),
                    () -> assertTrue(hotel.getAmenities().isEmpty())
            );
        }

        @Test
        @DisplayName("Builder should create entity with all fields")
        void builder_withAllFields_shouldCreateEntity() {
            Address customAddress = Address.builder().houseNumber(100).build();
            List<Contacts> customContacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).build()
            );
            ArrivalTime customArrivalTime = ArrivalTime.builder().checkIn(LocalTime.of(10, 0)).build();
            List<String> customAmenities = List.of("WiFi", "Parking");

            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .name("Custom Hotel")
                    .brand("Custom Brand")
                    .description("Custom Description")
                    .address(customAddress)
                    .contacts(customContacts)
                    .arrivalTime(customArrivalTime)
                    .amenities(customAmenities)
                    .build();

            assertAll(
                    () -> assertEquals(1L, hotel.getId()),
                    () -> assertEquals("Custom Hotel", hotel.getName()),
                    () -> assertEquals("Custom Brand", hotel.getBrand()),
                    () -> assertEquals("Custom Description", hotel.getDescription()),
                    () -> assertEquals(customAddress, hotel.getAddress()),
                    () -> assertEquals(customContacts, hotel.getContacts()),
                    () -> assertEquals(customArrivalTime, hotel.getArrivalTime()),
                    () -> assertEquals(customAmenities, hotel.getAmenities())
            );
        }

        @Test
        @DisplayName("Builder should allow chaining")
        void builder_shouldAllowChaining() {
            Address customAddress = Address.builder().houseNumber(100).build();
            List<Contacts> customContacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).build()
            );

            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .name("Test")
                    .brand("Test")
                    .address(customAddress)
                    .contacts(customContacts)
                    .build();

            Hotel sameHotel = hotel.toBuilder().build();

            assertEquals(hotel, sameHotel);
        }
    }
}