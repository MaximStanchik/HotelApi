package org.stanchik.hotelApi.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.stanchik.hotelApi.dto.request.*;
import org.stanchik.hotelApi.dto.response.*;
import org.stanchik.hotelApi.entity.*;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.lang.reflect.Field;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HotelMapper: unit tests")
class HotelMapperTest {

    private static HotelMapper createHotelMapper() {
        HotelMapperImpl impl = new HotelMapperImpl();

        AddressMapper addressMapper = Mappers.getMapper(AddressMapper.class);
        ContactsMapper contactsMapper = Mappers.getMapper(ContactsMapper.class);
        ArrivalTimeMapper arrivalTimeMapper = Mappers.getMapper(ArrivalTimeMapper.class);

        inject(impl, "addressMapper", addressMapper);
        inject(impl, "contactsMapper", contactsMapper);
        inject(impl, "arrivalTimeMapper", arrivalTimeMapper);

        return impl;
    }

    private static void inject(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to inject field: " + fieldName, e);
        }
    }

    private final HotelMapper hotelMapper = createHotelMapper();
    private final AddressMapper addressMapper = Mappers.getMapper(AddressMapper.class);
    private final ContactsMapper contactsMapper = Mappers.getMapper(ContactsMapper.class);
    private final ArrivalTimeMapper arrivalTimeMapper = Mappers.getMapper(ArrivalTimeMapper.class);

    private HotelCreateRequestDTO validCreateRequest;
    private Hotel validHotelEntity;

    @BeforeEach
    void setUp() {
        AddressRequestDTO addressRequest = new AddressRequestDTO(
                9, "Pobediteley Avenue", "Minsk", "Belarus", "220004"
        );

        List<ContactsRequestDTO> contactsRequests = List.of(
                new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+375 17 309-80-00", 0),
                new ContactsRequestDTO(ContactMethodTypeEnum.EMAIL, "doubletreeminsk.info@hilton.com", 1),
                new ContactsRequestDTO(ContactMethodTypeEnum.WEBSITE, "https://www.hilton.com", 2)
        );

        ArrivalTimeRequestDTO arrivalRequest = new ArrivalTimeRequestDTO(
                LocalTime.of(14, 0), LocalTime.of(12, 0)
        );

        validCreateRequest = new HotelCreateRequestDTO(
                "DoubleTree by Hilton Minsk",
                "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital...",
                "Hilton",
                addressRequest,
                contactsRequests,
                arrivalRequest
        );

        Address address = addressMapper.toEntity(addressRequest);

        List<Contacts> contacts = contactsRequests.stream()
                .map(contactsMapper::toEntity)
                .toList();

        ArrivalTime arrivalTime = arrivalTimeMapper.toEntity(arrivalRequest);

        validHotelEntity = Hotel.builder()
                .id(1L)
                .name(validCreateRequest.name())
                .description(validCreateRequest.description())
                .brand(validCreateRequest.brand())
                .address(address)
                .contacts(new ArrayList<>(contacts))
                .arrivalTime(arrivalTime)
                .amenities(List.of("Free WiFi", "Parking", "Pool", "Gym", "Restaurant"))
                .build();

        // Set back references
        validHotelEntity.getContacts().forEach(c -> c.setHotel(validHotelEntity));
    }

    @Nested
    @DisplayName("toEntity() comprehensive tests")
    class ToEntityComprehensiveTests {

        @Test
        @DisplayName("Should map complete HotelCreateRequestDTO to Hotel entity with all nested objects")
        void shouldMapCompleteRequestToEntityWithAllNestedObjects() {
            Hotel hotel = hotelMapper.toEntity(validCreateRequest);

            // Hotel fields
            assertAll("Hotel fields",
                    () -> assertThat(hotel.getId()).isNull(),
                    () -> assertThat(hotel.getName()).isEqualTo("DoubleTree by Hilton Minsk"),
                    () -> assertThat(hotel.getDescription()).isEqualTo(validCreateRequest.description()),
                    () -> assertThat(hotel.getBrand()).isEqualTo("Hilton"),
                    () -> assertThat(hotel.getAmenities()).isNotNull().isEmpty()
            );

            // Address mapping
            assertAll("Address mapping",
                    () -> assertThat(hotel.getAddress()).isNotNull(),
                    () -> assertThat(hotel.getAddress().getHouseNumber()).isEqualTo(9),
                    () -> assertThat(hotel.getAddress().getStreet()).isEqualTo("Pobediteley Avenue"),
                    () -> assertThat(hotel.getAddress().getCity()).isEqualTo("Minsk"),
                    () -> assertThat(hotel.getAddress().getCountry()).isEqualTo("Belarus"),
                    () -> assertThat(hotel.getAddress().getPostCode()).isEqualTo("220004")
            );

            // Contacts mapping
            assertAll("Contacts mapping",
                    () -> assertThat(hotel.getContacts()).hasSize(3),
                    () -> assertThat(hotel.getContacts().get(0).getContactType()).isEqualTo(ContactMethodTypeEnum.PHONE),
                    () -> assertThat(hotel.getContacts().get(0).getContactValue()).isEqualTo("+375 17 309-80-00"),
                    () -> assertThat(hotel.getContacts().get(0).getDisplayOrder()).isEqualTo(0),
                    () -> assertThat(hotel.getContacts().get(1).getContactType()).isEqualTo(ContactMethodTypeEnum.EMAIL),
                    () -> assertThat(hotel.getContacts().get(1).getContactValue()).isEqualTo("doubletreeminsk.info@hilton.com"),
                    () -> assertThat(hotel.getContacts().get(2).getContactType()).isEqualTo(ContactMethodTypeEnum.WEBSITE)
            );

            // ArrivalTime mapping
            assertAll("ArrivalTime mapping",
                    () -> assertThat(hotel.getArrivalTime()).isNotNull(),
                    () -> assertThat(hotel.getArrivalTime().getCheckIn()).isEqualTo(LocalTime.of(14, 0)),
                    () -> assertThat(hotel.getArrivalTime().getCheckOut()).isEqualTo(LocalTime.of(12, 0))
            );
        }

        @Test
        @DisplayName("Should set back references for all contacts")
        void shouldSetBackReferencesForAllContacts() {
            Hotel hotel = hotelMapper.toEntity(validCreateRequest);

            hotel.getContacts().forEach(contact ->
                    assertThat(contact.getHotel()).isSameAs(hotel)
            );
        }

        @ParameterizedTest
        @MethodSource("provideVariationsOfCreateRequests")
        @DisplayName("Should handle various combinations of optional fields")
        void shouldHandleOptionalFieldVariations(HotelCreateRequestDTO request,
                                                 String expectedDesc,
                                                 List<ContactsRequestDTO> expectedContacts,
                                                 LocalTime expectedCheckOut) {
            Hotel hotel = hotelMapper.toEntity(request);

            assertAll(
                    () -> assertThat(hotel.getDescription()).isEqualTo(expectedDesc),
                    () -> assertThat(hotel.getContacts()).hasSize(expectedContacts.size()),
                    () -> assertThat(hotel.getArrivalTime().getCheckOut()).isEqualTo(expectedCheckOut)
            );
        }

        static Stream<Arguments> provideVariationsOfCreateRequests() {
            AddressRequestDTO addr = new AddressRequestDTO(1, "St", "City", "Country", "123456");
            ArrivalTimeRequestDTO arrivalWithCheckOut = new ArrivalTimeRequestDTO(LocalTime.of(14, 0), LocalTime.of(12, 0));
            ArrivalTimeRequestDTO arrivalWithoutCheckOut = new ArrivalTimeRequestDTO(LocalTime.of(14, 0), null);

            List<ContactsRequestDTO> singleContact = List.of(
                    new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+123", 0)
            );

            List<ContactsRequestDTO> multipleContacts = List.of(
                    new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+123", 0),
                    new ContactsRequestDTO(ContactMethodTypeEnum.EMAIL, "a@b.com", 1)
            );

            return Stream.of(
                    Arguments.of(
                            new HotelCreateRequestDTO("Hotel1", null, "Brand", addr, singleContact, arrivalWithCheckOut),
                            null, singleContact, LocalTime.of(12, 0)
                    ),
                    Arguments.of(
                            new HotelCreateRequestDTO("Hotel2", "Desc", "Brand", addr, singleContact, arrivalWithoutCheckOut),
                            "Desc", singleContact, null
                    ),
                    Arguments.of(
                            new HotelCreateRequestDTO("Hotel3", "Desc", "Brand", addr, multipleContacts, arrivalWithCheckOut),
                            "Desc", multipleContacts, LocalTime.of(12, 0)
                    )
            );
        }

        @Test
        @DisplayName("Should handle null displayOrder in contacts by setting default")
        void shouldSetDefaultDisplayOrderForNullDisplayOrder() {
            List<ContactsRequestDTO> contactsWithNullOrder = List.of(
                    new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+123", null),
                    new ContactsRequestDTO(ContactMethodTypeEnum.EMAIL, "a@b.com", 5)
            );

            HotelCreateRequestDTO request = new HotelCreateRequestDTO(
                    validCreateRequest.name(),
                    validCreateRequest.description(),
                    validCreateRequest.brand(),
                    validCreateRequest.address(),
                    contactsWithNullOrder,
                    validCreateRequest.arrivalTime()
            );

            Hotel hotel = hotelMapper.toEntity(request);

            assertAll(
                    () -> assertThat(hotel.getContacts().get(0).getDisplayOrder()).isEqualTo(0),
                    () -> assertThat(hotel.getContacts().get(1).getDisplayOrder()).isEqualTo(5)
            );
        }

        @Test
        @DisplayName("Should handle empty contacts list")
        void shouldHandleEmptyContactsList() {
            HotelCreateRequestDTO request = new HotelCreateRequestDTO(
                    validCreateRequest.name(),
                    validCreateRequest.description(),
                    validCreateRequest.brand(),
                    validCreateRequest.address(),
                    List.of(),
                    validCreateRequest.arrivalTime()
            );

            Hotel hotel = hotelMapper.toEntity(request);

            assertThat(hotel.getContacts()).isEmpty();
        }

        @Test
        @DisplayName("Should skip null contact elements and set displayOrder to 0 when null")
        void shouldSkipNullContactElementsAndSetDefaultDisplayOrder() {
            List<ContactsRequestDTO> contacts = new ArrayList<>();
            contacts.add(null);
            contacts.add(new ContactsRequestDTO(ContactMethodTypeEnum.PHONE, "+123", null));

            HotelCreateRequestDTO request = new HotelCreateRequestDTO(
                    "Hotel",
                    null,
                    "Brand",
                    new AddressRequestDTO(1, "St", "City", "Country", "123456"),
                    contacts,
                    new ArrivalTimeRequestDTO(LocalTime.of(14, 0), LocalTime.of(12, 0))
            );

            Hotel hotel = hotelMapper.toEntity(request);

            assertThat(hotel.getContacts()).hasSize(2);
            assertThat(hotel.getContacts().get(0)).isNull();
            assertThat(hotel.getContacts().get(1).getDisplayOrder()).isEqualTo(0);
            assertThat(hotel.getContacts().get(1).getHotel()).isSameAs(hotel);
        }

        @Test
        @DisplayName("setContactsBackReference should skip null contact and default displayOrder")
        void setContactsBackReference_shouldSkipNullAndDefaultDisplayOrder() {
            Hotel hotel = Hotel.builder().build();
            List<Contacts> contacts = new ArrayList<>();
            contacts.add(null);
            contacts.add(Contacts.builder()
                    .contactType(ContactMethodTypeEnum.PHONE)
                    .contactValue("+1")
                    .displayOrder(null)
                    .build());
            hotel.setContacts(contacts);

            hotelMapper.setContactsBackReference(hotel);

            assertNull(hotel.getContacts().get(0));
            assertSame(hotel, hotel.getContacts().get(1).getHotel());
            assertEquals(0, hotel.getContacts().get(1).getDisplayOrder());
        }
    }

    @Nested
    @DisplayName("toDetailResponse() comprehensive tests")
    class ToDetailResponseComprehensiveTests {

        @Test
        @DisplayName("Should map complete Hotel entity to HotelDetailResponseDTO with all nested objects")
        void shouldMapCompleteEntityToDetailResponseWithAllNestedObjects() {
            HotelDetailResponseDTO response = hotelMapper.toDetailResponse(validHotelEntity);

            // Hotel fields
            assertAll("Hotel fields",
                    () -> assertThat(response.id()).isEqualTo(1L),
                    () -> assertThat(response.name()).isEqualTo("DoubleTree by Hilton Minsk"),
                    () -> assertThat(response.description()).isEqualTo(validCreateRequest.description()),
                    () -> assertThat(response.brand()).isEqualTo("Hilton"),
                    () -> assertThat(response.amenities()).hasSize(5)
            );

            // Address mapping
            assertAll("Address mapping",
                    () -> assertThat(response.address()).isNotNull(),
                    () -> assertThat(response.address().houseNumber()).isEqualTo(9),
                    () -> assertThat(response.address().street()).isEqualTo("Pobediteley Avenue"),
                    () -> assertThat(response.address().city()).isEqualTo("Minsk"),
                    () -> assertThat(response.address().country()).isEqualTo("Belarus"),
                    () -> assertThat(response.address().postCode()).isEqualTo("220004")
            );

            // Contacts mapping
            assertAll("Contacts mapping",
                    () -> assertThat(response.contacts()).hasSize(3),
                    () -> assertThat(response.contacts().get(0).contactType()).isEqualTo(ContactMethodTypeEnum.PHONE),
                    () -> assertThat(response.contacts().get(0).contactValue()).isEqualTo("+375 17 309-80-00"),
                    () -> assertThat(response.contacts().get(0).displayOrder()).isEqualTo(0),
                    () -> assertThat(response.contacts().get(1).contactType()).isEqualTo(ContactMethodTypeEnum.EMAIL)
            );

            // ArrivalTime mapping
            assertAll("ArrivalTime mapping",
                    () -> assertThat(response.arrivalTime()).isNotNull(),
                    () -> assertThat(response.arrivalTime().checkIn()).isEqualTo(LocalTime.of(14, 0)),
                    () -> assertThat(response.arrivalTime().checkOut()).isEqualTo(LocalTime.of(12, 0))
            );
        }

        @Test
        @DisplayName("Should handle entity with null optional fields")
        void shouldHandleEntityWithNullOptionalFields() {
            validHotelEntity.setDescription(null);
            validHotelEntity.setAmenities(null);

            HotelDetailResponseDTO response = hotelMapper.toDetailResponse(validHotelEntity);

            assertAll(
                    () -> assertThat(response.description()).isNull(),
                    () -> assertThat(response.amenities()).isNull()
            );
        }

        @Test
        @DisplayName("Should handle entity with empty collections")
        void shouldHandleEntityWithEmptyCollections() {
            validHotelEntity.setContacts(new ArrayList<>());
            validHotelEntity.setAmenities(new ArrayList<>());

            HotelDetailResponseDTO response = hotelMapper.toDetailResponse(validHotelEntity);

            assertAll(
                    () -> assertThat(response.contacts()).isEmpty(),
                    () -> assertThat(response.amenities()).isEmpty()
            );
        }
    }

    @Nested
    @DisplayName("toSummaryResponse() comprehensive tests")
    class ToSummaryResponseComprehensiveTests {

        @Test
        @DisplayName("Should map Hotel entity to HotelSummaryResponseDTO with formatted address and phone")
        void shouldMapEntityToSummaryResponseWithFormattedAddressAndPhone() {
            HotelSummaryResponseDTO response = hotelMapper.toSummaryResponse(validHotelEntity);

            assertAll(
                    () -> assertThat(response.id()).isEqualTo(1L),
                    () -> assertThat(response.name()).isEqualTo("DoubleTree by Hilton Minsk"),
                    () -> assertThat(response.description()).isEqualTo(validCreateRequest.description()),
                    () -> assertThat(response.phone()).isEqualTo("+375 17 309-80-00"),
                    () -> assertThat(response.address()).isEqualTo("9 Pobediteley Avenue, Minsk, 220004, Belarus")
            );
        }

        @Test
        @DisplayName("Should extract phone with lowest display order from multiple phone contacts")
        void shouldExtractPhoneWithLowestDisplayOrder() {
            List<Contacts> contactsWithMultiplePhones = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+111").displayOrder(3).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+222").displayOrder(1).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+333").displayOrder(2).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.EMAIL).contactValue("email").displayOrder(0).build()
            );

            validHotelEntity.setContacts(contactsWithMultiplePhones);
            HotelSummaryResponseDTO response = hotelMapper.toSummaryResponse(validHotelEntity);

            assertThat(response.phone()).isEqualTo("+222");
        }

        @Test
        @DisplayName("Should handle null phone when no phone contact exists")
        void shouldHandleNullPhoneWhenNoPhoneContact() {
            List<Contacts> contactsWithoutPhone = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.EMAIL).contactValue("a@b.com").build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.WEBSITE).contactValue("site.com").build()
            );

            validHotelEntity.setContacts(contactsWithoutPhone);
            HotelSummaryResponseDTO response = hotelMapper.toSummaryResponse(validHotelEntity);

            assertThat(response.phone()).isNull();
        }

        @ParameterizedTest
        @MethodSource("provideAddressFormattingScenarios")
        @DisplayName("Should format address correctly in various scenarios")
        void shouldFormatAddressCorrectly(Address address, String expectedFormat) {
            validHotelEntity.setAddress(address);
            HotelSummaryResponseDTO response = hotelMapper.toSummaryResponse(validHotelEntity);

            assertThat(response.address()).isEqualTo(expectedFormat);
        }

        static Stream<Arguments> provideAddressFormattingScenarios() {
            return Stream.of(
                    Arguments.of(
                            Address.builder().houseNumber(10).street("Main St").city("NYC").postCode("10001").country("USA").build(),
                            "10 Main St, NYC, 10001, USA"
                    ),
                    Arguments.of(
                            Address.builder().houseNumber(5).street("").city("Paris").postCode("75001").country("France").build(),
                            "5, Paris, 75001, France"
                    ),
                    Arguments.of(
                            Address.builder().houseNumber(null).street("Broadway").city("NYC").postCode(null).country(null).build(),
                            "Broadway, NYC"
                    ),
                    Arguments.of(
                            Address.builder().houseNumber(1).street("St").city("").postCode("").country("").build(),
                            "1 St"
                    ),
                    Arguments.of(
                            Address.builder().houseNumber(null).street(null).city(null).postCode(null).country(null).build(),
                            null
                    )
            );
        }
    }

    @Nested
    @DisplayName("formatAddress() static method tests")
    class FormatAddressStaticMethodTests {

        @Test
        @DisplayName("Should format complete address correctly")
        void shouldFormatCompleteAddress() {
            Address address = Address.builder()
                    .houseNumber(9)
                    .street("Pobediteley Avenue")
                    .city("Minsk")
                    .postCode("220004")
                    .country("Belarus")
                    .build();

            String formatted = HotelMapper.formatAddress(address);
            assertThat(formatted).isEqualTo("9 Pobediteley Avenue, Minsk, 220004, Belarus");
        }

        @ParameterizedTest
        @MethodSource("providePartialAddresses")
        @DisplayName("Should handle partial addresses correctly")
        void shouldHandlePartialAddresses(Address address, String expected) {
            assertThat(HotelMapper.formatAddress(address)).isEqualTo(expected);
        }

        static Stream<Arguments> providePartialAddresses() {
            return Stream.of(
                    Arguments.of(
                            Address.builder().houseNumber(10).street("Main St").build(),
                            "10 Main St"
                    ),
                    Arguments.of(
                            Address.builder().city("Minsk").country("Belarus").build(),
                            "Minsk, Belarus"
                    ),
                    Arguments.of(
                            Address.builder().postCode("220004").build(),
                            "220004"
                    ),
                    Arguments.of(
                            Address.builder().houseNumber(1).street("St").city("City").build(),
                            "1 St, City"
                    ),
                    Arguments.of(
                            Address.builder().build(),
                            null
                    )
            );
        }

        @Test
        @DisplayName("Should return null for null address")
        void shouldReturnNullForNullAddress() {
            assertThat(HotelMapper.formatAddress(null)).isNull();
        }
    }

    @Nested
    @DisplayName("extractPhone() static method tests")
    class ExtractPhoneStaticMethodTests {

        @Test
        @DisplayName("Should extract phone from contacts list")
        void shouldExtractPhoneFromContacts() {
            List<Contacts> contacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+123").displayOrder(1).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.EMAIL).contactValue("email").displayOrder(0).build()
            );

            assertThat(HotelMapper.extractPhone(contacts)).isEqualTo("+123");
        }

        @Test
        @DisplayName("Should select phone with minimum display order")
        void shouldSelectPhoneWithMinDisplayOrder() {
            List<Contacts> contacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+111").displayOrder(3).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+222").displayOrder(1).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+333").displayOrder(2).build()
            );

            assertThat(HotelMapper.extractPhone(contacts)).isEqualTo("+222");
        }

        @Test
        @DisplayName("Should handle null display order (treat as 0)")
        void shouldHandleNullDisplayOrder() {
            List<Contacts> contacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+111").displayOrder(null).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+222").displayOrder(1).build()
            );

            // The one with null display order should be considered (null < 1)
            assertThat(HotelMapper.extractPhone(contacts)).isEqualTo("+111");
        }

        @Test
        @DisplayName("Should return null if no phone contacts")
        void shouldReturnNullIfNoPhoneContacts() {
            List<Contacts> contacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.EMAIL).contactValue("a@b.com").build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.WEBSITE).contactValue("site.com").build()
            );

            assertThat(HotelMapper.extractPhone(contacts)).isNull();
        }

        @Test
        @DisplayName("Should return null for empty list")
        void shouldReturnNullForEmptyList() {
            assertThat(HotelMapper.extractPhone(List.of())).isNull();
        }

        @Test
        @DisplayName("Should return null for null list")
        void shouldReturnNullForNullList() {
            assertThat(HotelMapper.extractPhone(null)).isNull();
        }

        @Test
        @DisplayName("Should handle list with null elements")
        void shouldHandleListWithNullElements() {
            List<Contacts> contacts = new ArrayList<>();
            contacts.add(null);
            contacts.add(Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+123").build());

            assertThat(HotelMapper.extractPhone(contacts)).isEqualTo("+123");
        }

        @Test
        @DisplayName("Should handle contacts with null contactValue")
        void shouldHandleNullContactValue() {
            List<Contacts> contacts = List.of(
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue(null).build(),
                    Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).contactValue("+123").build()
            );

            assertThat(HotelMapper.extractPhone(contacts)).isEqualTo("+123");
        }
    }

    @Nested
    @DisplayName("Integration with other mappers tests")
    class IntegrationWithOtherMappersTests {

        @Test
        @DisplayName("Full cycle: request -> entity -> detail response should preserve all data")
        void fullCycleRequestToEntityToDetailResponseShouldPreserveData() {
            Hotel entity = hotelMapper.toEntity(validCreateRequest);
            HotelDetailResponseDTO response = hotelMapper.toDetailResponse(entity);

            assertAll(
                    () -> assertThat(response.name()).isEqualTo(validCreateRequest.name()),
                    () -> assertThat(response.description()).isEqualTo(validCreateRequest.description()),
                    () -> assertThat(response.brand()).isEqualTo(validCreateRequest.brand()),
                    () -> assertThat(response.address().houseNumber()).isEqualTo(validCreateRequest.address().houseNumber()),
                    () -> assertThat(response.contacts()).hasSize(validCreateRequest.contacts().size()),
                    () -> assertThat(response.arrivalTime().checkIn()).isEqualTo(validCreateRequest.arrivalTime().checkIn())
            );
        }

        @Test
        @DisplayName("Full cycle: request -> entity -> summary response should preserve key data")
        void fullCycleRequestToEntityToSummaryResponseShouldPreserveKeyData() {
            Hotel entity = hotelMapper.toEntity(validCreateRequest);
            HotelSummaryResponseDTO response = hotelMapper.toSummaryResponse(entity);

            assertAll(
                    () -> assertThat(response.name()).isEqualTo(validCreateRequest.name()),
                    () -> assertThat(response.description()).isEqualTo(validCreateRequest.description()),
                    () -> assertThat(response.phone()).isEqualTo("+375 17 309-80-00")
            );
        }

        @Test
        @DisplayName("Entity -> detail response -> should use same values as original entity")
        void entityToDetailResponseShouldReflectEntityState() {
            HotelDetailResponseDTO response = hotelMapper.toDetailResponse(validHotelEntity);

            assertAll(
                    () -> assertThat(response.name()).isEqualTo(validHotelEntity.getName()),
                    () -> assertThat(response.brand()).isEqualTo(validHotelEntity.getBrand()),
                    () -> assertThat(response.address().houseNumber()).isEqualTo(validHotelEntity.getAddress().getHouseNumber()),
                    () -> assertThat(response.contacts().size()).isEqualTo(validHotelEntity.getContacts().size()),
                    () -> assertThat(response.amenities().size()).isEqualTo(validHotelEntity.getAmenities().size())
            );
        }
    }

    @Nested
    @DisplayName("Null safety and edge cases tests")
    class NullSafetyAndEdgeCasesTests {

        @Test
        @DisplayName("toEntity with null should return null")
        void toEntityWithNullShouldReturnNull() {
            assertThat(hotelMapper.toEntity(null)).isNull();
        }

        @Test
        @DisplayName("toDetailResponse with null should return null")
        void toDetailResponseWithNullShouldReturnNull() {
            assertThat(hotelMapper.toDetailResponse(null)).isNull();
        }

        @Test
        @DisplayName("toSummaryResponse with null should return null")
        void toSummaryResponseWithNullShouldReturnNull() {
            assertThat(hotelMapper.toSummaryResponse(null)).isNull();
        }

        @Test
        @DisplayName("AfterMapping should handle null contacts list")
        void afterMappingShouldHandleNullContacts() {
            Hotel hotel = Hotel.builder().build();
            hotel.setContacts(null);

            // This should not throw NPE
            hotelMapper.setContactsBackReference(hotel);

            assertThat(hotel.getContacts()).isNull();
        }

        @Test
        @DisplayName("AfterMapping should handle contacts list with null elements")
        void afterMappingShouldHandleContactsWithNullElements() {
            List<Contacts> contactsWithNull = new ArrayList<>();
            contactsWithNull.add(null);
            contactsWithNull.add(Contacts.builder().contactType(ContactMethodTypeEnum.PHONE).build());

            Hotel hotel = Hotel.builder().contacts(contactsWithNull).build();

            // This should not throw NPE
            hotelMapper.setContactsBackReference(hotel);

            assertThat(hotel.getContacts().get(1).getHotel()).isSameAs(hotel);
        }
    }
}