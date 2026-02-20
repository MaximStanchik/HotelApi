package org.stanchik.hotelApi.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.stanchik.hotelApi.dto.request.ContactsRequestDTO;
import org.stanchik.hotelApi.dto.response.ContactsResponseDTO;
import org.stanchik.hotelApi.entity.Contacts;
import org.stanchik.hotelApi.entity.Hotel;
import org.stanchik.hotelApi.entity.enums.ContactMethodTypeEnum;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DisplayName("ContactsMapper: comprehensive unit tests")
class ContactsMapperTest {

    @Autowired
    private ContactsMapper contactsMapper;

    private ContactsRequestDTO validRequestDto;
    private Contacts validEntity;

    @BeforeEach
    void setUp() {
        validRequestDto = new ContactsRequestDTO(
                ContactMethodTypeEnum.PHONE,
                "+375 17 309-80-00",
                0
        );

        validEntity = Contacts.builder()
                .id(1L)
                .contactType(ContactMethodTypeEnum.PHONE)
                .contactValue("+375 17 309-80-00")
                .displayOrder(5)
                .hotel(Hotel.builder().id(100L).build())
                .build();
    }

    @Nested
    @DisplayName("toEntity() method tests")
    class ToEntityMethodTests {

        @Test
        @DisplayName("Should map all fields from request DTO to entity")
        void shouldMapAllFieldsFromRequestToEntity() {
            Contacts entity = contactsMapper.toEntity(validRequestDto);

            assertAll(
                    () -> assertThat(entity.getId()).isNull(),
                    () -> assertThat(entity.getHotel()).isNull(),
                    () -> assertThat(entity.getContactType()).isEqualTo(ContactMethodTypeEnum.PHONE),
                    () -> assertThat(entity.getContactValue()).isEqualTo("+375 17 309-80-00"),
                    () -> assertThat(entity.getDisplayOrder()).isEqualTo(0)
            );
        }

        @ParameterizedTest
        @EnumSource(ContactMethodTypeEnum.class)
        @DisplayName("Should handle all contact types")
        void shouldHandleAllContactTypes(ContactMethodTypeEnum type) {
            ContactsRequestDTO dto = new ContactsRequestDTO(type, "value", 1);
            Contacts entity = contactsMapper.toEntity(dto);

            assertThat(entity.getContactType()).isEqualTo(type);
        }

        @Test
        @DisplayName("Should set default displayOrder to 0 when null")
        void shouldSetDefaultDisplayOrderWhenNull() {
            ContactsRequestDTO dto = new ContactsRequestDTO(
                    ContactMethodTypeEnum.EMAIL,
                    "test@email.com",
                    null
            );

            Contacts entity = contactsMapper.toEntity(dto);

            assertThat(entity.getDisplayOrder()).isEqualTo(0);
        }

        @ParameterizedTest
        @MethodSource("provideEdgeCaseContactValues")
        @DisplayName("Should handle edge case contact values")
        void shouldHandleEdgeCaseContactValues(String contactValue, Integer displayOrder) {
            ContactsRequestDTO dto = new ContactsRequestDTO(
                    ContactMethodTypeEnum.OTHER,
                    contactValue,
                    displayOrder
            );

            Contacts entity = contactsMapper.toEntity(dto);

            assertAll(
                    () -> assertThat(entity.getContactValue()).isEqualTo(contactValue),
                    () -> assertThat(entity.getDisplayOrder()).isEqualTo(displayOrder != null ? displayOrder : 0)
            );
        }

        static Stream<Arguments> provideEdgeCaseContactValues() {
            return Stream.of(
                    Arguments.of("", 0),
                    Arguments.of(" ", 1),
                    Arguments.of("a".repeat(255), 100),
                    Arguments.of("@#$%^&*()", -1),
                    Arguments.of(null, null),
                    Arguments.of("+1234567890", Integer.MAX_VALUE),
                    Arguments.of("very-long-email-address-that-might-exceed-normal-length-but-is-still-valid@very-long-domain-name-with-many-subdomains.com", 999)
            );
        }
    }

    @Nested
    @DisplayName("toResponse() method tests")
    class ToResponseMethodTests {

        @Test
        @DisplayName("Should map all fields from entity to response DTO")
        void shouldMapAllFieldsFromEntityToResponse() {
            ContactsResponseDTO response = contactsMapper.toResponse(validEntity);

            assertAll(
                    () -> assertThat(response.contactType()).isEqualTo(ContactMethodTypeEnum.PHONE),
                    () -> assertThat(response.contactValue()).isEqualTo("+375 17 309-80-00"),
                    () -> assertThat(response.displayOrder()).isEqualTo(5)
            );
        }

        @Test
        @DisplayName("Should handle entity with null displayOrder")
        void shouldHandleNullDisplayOrder() {
            Contacts entity = Contacts.builder()
                    .contactType(ContactMethodTypeEnum.EMAIL)
                    .contactValue("test@email.com")
                    .displayOrder(null)
                    .build();

            ContactsResponseDTO response = contactsMapper.toResponse(entity);

            assertThat(response.displayOrder()).isNull();
        }

        @Test
        @DisplayName("Should not map hotel and id to response")
        void shouldNotMapHotelAndId() {
            ContactsResponseDTO response = contactsMapper.toResponse(validEntity);

            assertThat(response).isExactlyInstanceOf(ContactsResponseDTO.class);
            assertThat(response.getClass().getDeclaredFields())
                    .extracting(Field::getName)
                    .doesNotContain("id", "hotel");
        }
    }

    @Nested
    @DisplayName("Bidirectional mapping consistency tests")
    class BidirectionalMappingTests {

        @Test
        @DisplayName("Mapping request -> entity -> response should preserve data")
        void shouldPreserveDataThroughFullCycle() {
            Contacts entity = contactsMapper.toEntity(validRequestDto);
            ContactsResponseDTO response = contactsMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(response.contactType()).isEqualTo(validRequestDto.contactType()),
                    () -> assertThat(response.contactValue()).isEqualTo(validRequestDto.contactValue()),
                    () -> assertThat(response.displayOrder()).isEqualTo(validRequestDto.displayOrder() != null ? validRequestDto.displayOrder() : 0)
            );
        }

        @Test
        @DisplayName("Multiple mappings of same object should produce same result")
        void multipleMappingsShouldBeConsistent() {
            ContactsResponseDTO first = contactsMapper.toResponse(validEntity);
            ContactsResponseDTO second = contactsMapper.toResponse(validEntity);

            assertThat(first).isEqualTo(second);
            assertThat(first.hashCode()).isEqualTo(second.hashCode());
        }
    }

    @Nested
    @DisplayName("Null safety tests")
    class NullSafetyTests {

        @Test
        @DisplayName("toEntity with null should return null")
        void toEntityWithNullShouldReturnNull() {
            Contacts entity = contactsMapper.toEntity(null);
            assertThat(entity).isNull();
        }

        @Test
        @DisplayName("toResponse with null should return null")
        void toResponseWithNullShouldReturnNull() {
            ContactsResponseDTO response = contactsMapper.toResponse(null);
            assertThat(response).isNull();
        }
    }
}