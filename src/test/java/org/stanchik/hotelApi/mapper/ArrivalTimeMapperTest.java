package org.stanchik.hotelApi.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.stanchik.hotelApi.dto.request.ArrivalTimeRequestDTO;
import org.stanchik.hotelApi.dto.response.ArrivalTimeResponseDTO;
import org.stanchik.hotelApi.entity.ArrivalTime;

import java.lang.reflect.Field;
import java.time.LocalTime;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DisplayName("ArrivalTimeMapper: comprehensive unit tests")
class ArrivalTimeMapperTest {

    @Autowired
    private ArrivalTimeMapper arrivalTimeMapper;

    private ArrivalTimeRequestDTO validRequestDto;
    private ArrivalTime validEntity;

    @BeforeEach
    void setUp() {
        validRequestDto = new ArrivalTimeRequestDTO(
                LocalTime.of(14, 0),
                LocalTime.of(12, 0)
        );

        validEntity = ArrivalTime.builder()
                .id(1L)
                .checkIn(LocalTime.of(14, 0))
                .checkOut(LocalTime.of(12, 0))
                .build();
    }

    @Nested
    @DisplayName("toEntity() method tests")
    class ToEntityMethodTests {

        @Test
        @DisplayName("Should map all fields from request DTO to entity")
        void shouldMapAllFieldsFromRequestToEntity() {
            ArrivalTime entity = arrivalTimeMapper.toEntity(validRequestDto);

            assertAll(
                    () -> assertThat(entity.getId()).isNull(),
                    () -> assertThat(entity.getCheckIn()).isEqualTo(LocalTime.of(14, 0)),
                    () -> assertThat(entity.getCheckOut()).isEqualTo(LocalTime.of(12, 0))
            );
        }

        @ParameterizedTest
        @MethodSource("provideTimeCombinations")
        @DisplayName("Should handle various time combinations")
        void shouldHandleVariousTimeCombinations(LocalTime checkIn, LocalTime checkOut) {
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(checkIn, checkOut);
            ArrivalTime entity = arrivalTimeMapper.toEntity(dto);

            assertAll(
                    () -> assertThat(entity.getCheckIn()).isEqualTo(checkIn),
                    () -> assertThat(entity.getCheckOut()).isEqualTo(checkOut)
            );
        }

        static Stream<Arguments> provideTimeCombinations() {
            return Stream.of(
                    Arguments.of(LocalTime.of(0, 0), LocalTime.of(0, 0)),
                    Arguments.of(LocalTime.of(23, 59), LocalTime.of(23, 59)),
                    Arguments.of(LocalTime.of(14, 30), LocalTime.of(11, 0)),
                    Arguments.of(LocalTime.of(6, 0), LocalTime.of(18, 0)),
                    Arguments.of(LocalTime.of(12, 0), null),
                    Arguments.of(LocalTime.of(12, 0), LocalTime.of(12, 0))
            );
        }

        @Test
        @DisplayName("Should handle checkOut as null")
        void shouldHandleNullCheckOut() {
            ArrivalTimeRequestDTO dto = new ArrivalTimeRequestDTO(LocalTime.of(14, 0), null);
            ArrivalTime entity = arrivalTimeMapper.toEntity(dto);

            assertThat(entity.getCheckOut()).isNull();
        }
    }

    @Nested
    @DisplayName("toResponse() method tests")
    class ToResponseMethodTests {

        @Test
        @DisplayName("Should map all fields from entity to response DTO")
        void shouldMapAllFieldsFromEntityToResponse() {
            ArrivalTimeResponseDTO response = arrivalTimeMapper.toResponse(validEntity);

            assertAll(
                    () -> assertThat(response.checkIn()).isEqualTo(LocalTime.of(14, 0)),
                    () -> assertThat(response.checkOut()).isEqualTo(LocalTime.of(12, 0))
            );
        }

        @Test
        @DisplayName("Should handle entity with null checkOut")
        void shouldHandleNullCheckOut() {
            ArrivalTime entity = ArrivalTime.builder()
                    .checkIn(LocalTime.of(14, 0))
                    .checkOut(null)
                    .build();

            ArrivalTimeResponseDTO response = arrivalTimeMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(response.checkIn()).isEqualTo(LocalTime.of(14, 0)),
                    () -> assertThat(response.checkOut()).isNull()
            );
        }

        @Test
        @DisplayName("Should not map id and name to response")
        void shouldNotMapIdAndName() {
            ArrivalTimeResponseDTO response = arrivalTimeMapper.toResponse(validEntity);

            assertThat(response).isExactlyInstanceOf(ArrivalTimeResponseDTO.class);
            assertThat(response.getClass().getDeclaredFields())
                    .extracting(Field::getName)
                    .doesNotContain("id", "name");
        }
    }

    @Nested
    @DisplayName("Bidirectional mapping consistency tests")
    class BidirectionalMappingTests {

        @Test
        @DisplayName("Mapping request -> entity -> response should preserve data")
        void shouldPreserveDataThroughFullCycle() {
            ArrivalTime entity = arrivalTimeMapper.toEntity(validRequestDto);
            ArrivalTimeResponseDTO response = arrivalTimeMapper.toResponse(entity);

            assertAll(
                    () -> assertThat(response.checkIn()).isEqualTo(validRequestDto.checkIn()),
                    () -> assertThat(response.checkOut()).isEqualTo(validRequestDto.checkOut())
            );
        }

        @Test
        @DisplayName("Multiple mappings of same object should produce same result")
        void multipleMappingsShouldBeConsistent() {
            ArrivalTimeResponseDTO first = arrivalTimeMapper.toResponse(validEntity);
            ArrivalTimeResponseDTO second = arrivalTimeMapper.toResponse(validEntity);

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
            ArrivalTime entity = arrivalTimeMapper.toEntity(null);
            assertThat(entity).isNull();
        }

        @Test
        @DisplayName("toResponse with null should return null")
        void toResponseWithNullShouldReturnNull() {
            ArrivalTimeResponseDTO response = arrivalTimeMapper.toResponse(null);
            assertThat(response).isNull();
        }
    }
}