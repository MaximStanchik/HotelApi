package org.stanchik.hotelApi.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.stanchik.hotelApi.dto.request.AddressRequestDTO;
import org.stanchik.hotelApi.dto.response.AddressResponseDTO;
import org.stanchik.hotelApi.entity.Address;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("AddressMapper: comprehensive unit tests")
class AddressMapperTest {

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private ApplicationContext applicationContext;

    private static final int DEFAULT_HOUSE_NUMBER = 9;
    private static final String DEFAULT_STREET = "Pobediteley Avenue";
    private static final String DEFAULT_CITY = "Minsk";
    private static final String DEFAULT_COUNTRY = "Belarus";
    private static final String DEFAULT_POST_CODE = "220004";
    private static final Long DEFAULT_ID = 1L;

    private AddressRequestDTO createAddressRequest() {
        return new AddressRequestDTO(
                DEFAULT_HOUSE_NUMBER,
                DEFAULT_STREET,
                DEFAULT_CITY,
                DEFAULT_COUNTRY,
                DEFAULT_POST_CODE
        );
    }

    private AddressRequestDTO createAddressRequest(Integer houseNumber, String street, String city, String country, String postCode) {
        return new AddressRequestDTO(houseNumber, street, city, country, postCode);
    }

    private Address createAddress() {
        return Address.builder()
                .id(DEFAULT_ID)
                .houseNumber(DEFAULT_HOUSE_NUMBER)
                .street(DEFAULT_STREET)
                .city(DEFAULT_CITY)
                .country(DEFAULT_COUNTRY)
                .postCode(DEFAULT_POST_CODE)
                .build();
    }

    private Address createAddress(Long id, Integer houseNumber, String street, String city, String country, String postCode) {
        return Address.builder()
                .id(id)
                .houseNumber(houseNumber)
                .street(street)
                .city(city)
                .country(country)
                .postCode(postCode)
                .build();
    }

    private Address createAddressWithNullFields() {
        return Address.builder()
                .houseNumber(null)
                .street(null)
                .city(null)
                .country(null)
                .postCode(null)
                .build();
    }

    private Address createAddressWithEmptyStrings() {
        return Address.builder()
                .houseNumber(1)
                .street("")
                .city("")
                .country("")
                .postCode("")
                .build();
    }

    private Address createAddressWithMaxLengths() {
        return Address.builder()
                .houseNumber(Integer.MAX_VALUE)
                .street("A".repeat(255))
                .city("B".repeat(100))
                .country("C".repeat(100))
                .postCode("D".repeat(20))
                .build();
    }

    @Nested
    @DisplayName("toEntity() method tests")
    class ToEntityMethodTests {

        @Test
        @DisplayName("Should map all fields from request DTO to entity")
        void shouldMapAllFieldsFromRequestToEntity() {
            AddressRequestDTO request = createAddressRequest();
            Address entity = addressMapper.toEntity(request);

            assertAll(
                    () -> assertThat(entity.getId()).isNull(),
                    () -> assertThat(entity.getHouseNumber()).isEqualTo(DEFAULT_HOUSE_NUMBER),
                    () -> assertThat(entity.getStreet()).isEqualTo(DEFAULT_STREET),
                    () -> assertThat(entity.getCity()).isEqualTo(DEFAULT_CITY),
                    () -> assertThat(entity.getCountry()).isEqualTo(DEFAULT_COUNTRY),
                    () -> assertThat(entity.getPostCode()).isEqualTo(DEFAULT_POST_CODE)
            );
        }

        @ParameterizedTest
        @MethodSource("org.stanchik.hotelApi.mapper.AddressMapperTest#provideEdgeCaseAddressRequests")
        @DisplayName("Should handle edge cases correctly")
        void shouldHandleEdgeCases(AddressRequestDTO dto, AddressRequestDTO expected) {
            Address entity = addressMapper.toEntity(dto);

            assertAll(
                    () -> assertThat(entity.getHouseNumber()).isEqualTo(expected.houseNumber()),
                    () -> assertThat(entity.getStreet()).isEqualTo(expected.street()),
                    () -> assertThat(entity.getCity()).isEqualTo(expected.city()),
                    () -> assertThat(entity.getCountry()).isEqualTo(expected.country()),
                    () -> assertThat(entity.getPostCode()).isEqualTo(expected.postCode())
            );
        }

        @Test
        @DisplayName("Should ignore id field even if present in source")
        void shouldIgnoreId() {
            AddressRequestDTO request = createAddressRequest(10, "Street", "City", "Country", "123456");
            Address entity = addressMapper.toEntity(request);

            assertAll(
                    () -> assertThat(entity.getId()).isNull(),
                    () -> assertThat(entity.getHouseNumber()).isEqualTo(10),
                    () -> assertThat(entity.getStreet()).isEqualTo("Street")
            );
        }

        @Test
        @DisplayName("Should map zero house number correctly")
        void shouldMapZeroHouseNumber() {
            AddressRequestDTO request = createAddressRequest(0, "Street", "City", "Country", "123456");
            Address entity = addressMapper.toEntity(request);

            assertThat(entity.getHouseNumber()).isZero();
        }

        @Test
        @DisplayName("Should map null values correctly")
        void shouldMapNullValues() {
            AddressRequestDTO request = createAddressRequest(null, null, null, null, null);
            Address entity = addressMapper.toEntity(request);

            assertAll(
                    () -> assertThat(entity.getHouseNumber()).isNull(),
                    () -> assertThat(entity.getStreet()).isNull(),
                    () -> assertThat(entity.getCity()).isNull(),
                    () -> assertThat(entity.getCountry()).isNull(),
                    () -> assertThat(entity.getPostCode()).isNull()
            );
        }
    }

    static Stream<Arguments> provideEdgeCaseAddressRequests() {
        return Stream.of(
                Arguments.of(
                        new AddressRequestDTO(1, "", "", "", ""),
                        new AddressRequestDTO(1, "", "", "", "")
                ),
                Arguments.of(
                        new AddressRequestDTO(Integer.MAX_VALUE, "A".repeat(255), "B".repeat(100), "C".repeat(100), "D".repeat(20)),
                        new AddressRequestDTO(Integer.MAX_VALUE, "A".repeat(255), "B".repeat(100), "C".repeat(100), "D".repeat(20))
                ),
                Arguments.of(
                        new AddressRequestDTO(0, null, null, null, null),
                        new AddressRequestDTO(0, null, null, null, null)
                ),
                Arguments.of(
                        new AddressRequestDTO(-1, "Street", "City", "Country", "123456"),
                        new AddressRequestDTO(-1, "Street", "City", "Country", "123456")
                )
        );
    }

    @Nested
    @DisplayName("toResponse() method tests")
    class ToResponseMethodTests {

        @Test
        @DisplayName("Should map all fields from entity to response DTO")
        void shouldMapAllFieldsFromEntityToResponse() {
            Address entity = createAddress();
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(response.houseNumber()).isEqualTo(DEFAULT_HOUSE_NUMBER),
                    () -> assertThat(response.street()).isEqualTo(DEFAULT_STREET),
                    () -> assertThat(response.city()).isEqualTo(DEFAULT_CITY),
                    () -> assertThat(response.country()).isEqualTo(DEFAULT_COUNTRY),
                    () -> assertThat(response.postCode()).isEqualTo(DEFAULT_POST_CODE)
            );
        }

        @ParameterizedTest
        @MethodSource("org.stanchik.hotelApi.mapper.AddressMapperTest#provideEdgeCaseAddressEntities")
        @DisplayName("Should handle entities with null fields")
        void shouldHandleNullFields(Address entity, AddressResponseDTO expected) {
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(response.houseNumber()).isEqualTo(expected.houseNumber()),
                    () -> assertThat(response.street()).isEqualTo(expected.street()),
                    () -> assertThat(response.city()).isEqualTo(expected.city()),
                    () -> assertThat(response.country()).isEqualTo(expected.country()),
                    () -> assertThat(response.postCode()).isEqualTo(expected.postCode())
            );
        }

        @Test
        @DisplayName("Should not map id field to response")
        void shouldNotMapId() {
            Address entity = createAddress(DEFAULT_ID, DEFAULT_HOUSE_NUMBER, DEFAULT_STREET, DEFAULT_CITY, DEFAULT_COUNTRY, DEFAULT_POST_CODE);
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertThat(response).isExactlyInstanceOf(AddressResponseDTO.class);
            assertThat(response.getClass().getDeclaredFields())
                    .extracting(Field::getName)
                    .doesNotContain("id");
        }

        @Test
        @DisplayName("Should map entity with only required fields")
        void shouldMapEntityWithOnlyRequiredFields() {
            Address entity = createAddress(null, 10, "Street", "City", "Country", "123456");
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(response.houseNumber()).isEqualTo(10),
                    () -> assertThat(response.street()).isEqualTo("Street"),
                    () -> assertThat(response.city()).isEqualTo("City"),
                    () -> assertThat(response.country()).isEqualTo("Country"),
                    () -> assertThat(response.postCode()).isEqualTo("123456")
            );
        }
    }

    static Stream<Arguments> provideEdgeCaseAddressEntities() {
        return Stream.of(
                Arguments.of(
                        Address.builder().houseNumber(null).street(null).city(null).country(null).postCode(null).build(),
                        new AddressResponseDTO(null, null, null, null, null)
                ),
                Arguments.of(
                        Address.builder().houseNumber(1).street("").city("").country("").postCode("").build(),
                        new AddressResponseDTO(1, "", "", "", "")
                ),
                Arguments.of(
                        Address.builder().houseNumber(Integer.MAX_VALUE).street("A".repeat(255)).city("B".repeat(100)).build(),
                        new AddressResponseDTO(Integer.MAX_VALUE, "A".repeat(255), "B".repeat(100), null, null)
                )
        );
    }

    @Nested
    @DisplayName("Bidirectional mapping consistency tests")
    class BidirectionalMappingTests {

        @Test
        @DisplayName("Mapping request -> entity -> response should preserve data")
        void shouldPreserveDataThroughFullCycle() {
            AddressRequestDTO request = createAddressRequest();
            Address entity = addressMapper.toEntity(request);
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(response.houseNumber()).isEqualTo(request.houseNumber()),
                    () -> assertThat(response.street()).isEqualTo(request.street()),
                    () -> assertThat(response.city()).isEqualTo(request.city()),
                    () -> assertThat(response.country()).isEqualTo(request.country()),
                    () -> assertThat(response.postCode()).isEqualTo(request.postCode())
            );
        }

        @Test
        @DisplayName("Multiple mappings of same object should produce same result")
        void multipleMappingsShouldBeConsistent() {
            Address entity = createAddress();
            AddressResponseDTO first = addressMapper.toResponse(entity);
            AddressResponseDTO second = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(first).isEqualTo(second),
                    () -> assertThat(first.hashCode()).isEqualTo(second.hashCode())
            );
        }

        @Test
        @DisplayName("Mapping with different objects should produce different results")
        void mappingWithDifferentObjectsShouldProduceDifferentResults() {
            Address entity1 = createAddress();
            Address entity2 = createAddress(2L, 10, "Different", "Different", "Different", "000000");

            AddressResponseDTO response1 = addressMapper.toResponse(entity1);
            AddressResponseDTO response2 = addressMapper.toResponse(entity2);

            assertThat(response1).isNotEqualTo(response2);
        }
    }

    @Nested
    @DisplayName("Null safety tests")
    class NullSafetyTests {

        @Test
        @DisplayName("toEntity with null should return null")
        void toEntityWithNullShouldReturnNull() {
            Address entity = addressMapper.toEntity(null);
            assertThat(entity).isNull();
        }

        @Test
        @DisplayName("toResponse with null should return null")
        void toResponseWithNullShouldReturnNull() {
            AddressResponseDTO response = addressMapper.toResponse(null);
            assertThat(response).isNull();
        }
    }

    @Nested
    @DisplayName("Edge cases with extreme values")
    class ExtremeValuesTests {

        @Test
        @DisplayName("Should handle minimum integer values")
        void shouldHandleMinimumIntegerValues() {
            AddressRequestDTO request = createAddressRequest(Integer.MIN_VALUE, "Street", "City", "Country", "123456");
            Address entity = addressMapper.toEntity(request);
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(entity.getHouseNumber()).isEqualTo(Integer.MIN_VALUE),
                    () -> assertThat(response.houseNumber()).isEqualTo(Integer.MIN_VALUE)
            );
        }

        @Test
        @DisplayName("Should handle maximum string lengths")
        void shouldHandleMaximumStringLengths() {
            String longStreet = "A".repeat(255);
            String longCity = "B".repeat(100);
            String longCountry = "C".repeat(100);
            String longPostCode = "D".repeat(20);

            AddressRequestDTO request = createAddressRequest(1, longStreet, longCity, longCountry, longPostCode);
            Address entity = addressMapper.toEntity(request);
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(entity.getStreet()).hasSize(255),
                    () -> assertThat(entity.getCity()).hasSize(100),
                    () -> assertThat(entity.getCountry()).hasSize(100),
                    () -> assertThat(entity.getPostCode()).hasSize(20),
                    () -> assertThat(response.street()).hasSize(255)
            );
        }

        @Test
        @DisplayName("Should handle Unicode characters")
        void shouldHandleUnicodeCharacters() {
            String unicodeStreet = "Улица Победы";
            String unicodeCity = "Минск";
            String unicodeCountry = "Беларусь";

            AddressRequestDTO request = createAddressRequest(1, unicodeStreet, unicodeCity, unicodeCountry, "123456");
            Address entity = addressMapper.toEntity(request);
            AddressResponseDTO response = addressMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(entity.getStreet()).isEqualTo(unicodeStreet),
                    () -> assertThat(entity.getCity()).isEqualTo(unicodeCity),
                    () -> assertThat(entity.getCountry()).isEqualTo(unicodeCountry),
                    () -> assertThat(response.street()).isEqualTo(unicodeStreet)
            );
        }
    }

    @Nested
    @DisplayName("Mapper implementation details")
    class MapperImplementationTests {

        @Test
        @DisplayName("Should be Spring bean")
        void shouldBeSpringBean() {
            assertThat(addressMapper).isNotNull();
        }

        @Test
        @DisplayName("Should be singleton")
        void shouldBeSingleton() {
            AddressMapper anotherInstance = applicationContext.getBean(AddressMapper.class);

            assertThat(addressMapper).isSameAs(anotherInstance);
        }
    }
}