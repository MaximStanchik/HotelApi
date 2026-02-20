package org.stanchik.hotelApi.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ArrivalTime entity tests")
class ArrivalTimeEntityTest {

    private ArrivalTime.ArrivalTimeBuilder arrivalTimeBuilder;

    private ArrivalTime arrivalTime;

    @BeforeEach
    void setUp() {
        arrivalTimeBuilder = ArrivalTime.builder()
                .checkIn(LocalTime.of(14, 0))
                .checkOut(LocalTime.of(12, 0));

        arrivalTime = createDefaultArrivalTime();
    }

    private ArrivalTime createDefaultArrivalTime() {
        return arrivalTimeBuilder.build();
    }

    private ArrivalTime createArrivalTimeWithId(Long id) {
        return arrivalTimeBuilder.id(id).build();
    }

    private ArrivalTime createArrivalTime(LocalTime checkIn, LocalTime checkOut) {
        return ArrivalTime.builder()
                .checkIn(checkIn)
                .checkOut(checkOut)
                .build();
    }

    @Test
    @DisplayName("Create entity with builder")
    void createEntity_withBuilder_shouldSetAllFields() {
        assertAll(
                () -> assertNotNull(arrivalTime),
                () -> assertNull(arrivalTime.getId()),
                () -> assertEquals(LocalTime.of(14, 0), arrivalTime.getCheckIn()),
                () -> assertEquals(LocalTime.of(12, 0), arrivalTime.getCheckOut())
        );
    }

    @Test
    @DisplayName("Create entity with id")
    void createEntity_withId_shouldSetId() {
        ArrivalTime arrivalTime = createArrivalTimeWithId(100L);
        assertEquals(100L, arrivalTime.getId());
    }

    @Test
    @DisplayName("Create entity with null checkOut")
    void createEntity_withNullCheckOut_shouldSetCheckOutNull() {
        ArrivalTime arrivalTime = createArrivalTime(LocalTime.of(14, 0), null);

        assertEquals(LocalTime.of(14, 0), arrivalTime.getCheckIn());
        assertNull(arrivalTime.getCheckOut());
    }

    @Nested
    @DisplayName("Field mutation tests")
    class FieldMutationTests {

        @Test
        @DisplayName("Should modify ID")
        void shouldModifyId() {
            arrivalTime.setId(100L);
            assertEquals(100L, arrivalTime.getId());
        }

        @Test
        @DisplayName("Should modify checkIn")
        void shouldModifyCheckIn() {
            arrivalTime.setCheckIn(LocalTime.of(15, 0));
            assertEquals(LocalTime.of(15, 0), arrivalTime.getCheckIn());
        }

        @ParameterizedTest
        @ValueSource(strings = {"00:00", "06:00", "12:00", "18:00", "23:59"})
        @DisplayName("Should modify checkIn with different times")
        void shouldModifyCheckInWithDifferentTimes(String timeStr) {
            LocalTime time = LocalTime.parse(timeStr);
            arrivalTime.setCheckIn(time);
            assertEquals(time, arrivalTime.getCheckIn());
        }

        @Test
        @DisplayName("Should modify checkOut")
        void shouldModifyCheckOut() {
            arrivalTime.setCheckOut(LocalTime.of(11, 0));
            assertEquals(LocalTime.of(11, 0), arrivalTime.getCheckOut());
        }

        @Test
        @DisplayName("Should set checkOut to null")
        void shouldSetCheckOutToNull() {
            arrivalTime.setCheckOut(null);
            assertNull(arrivalTime.getCheckOut());
        }

        @ParameterizedTest
        @ValueSource(strings = {"00:00", "10:00", "12:00", "14:00", "23:59"})
        @DisplayName("Should modify checkOut with different times")
        void shouldModifyCheckOutWithDifferentTimes(String timeStr) {
            LocalTime time = LocalTime.parse(timeStr);
            arrivalTime.setCheckOut(time);
            assertEquals(time, arrivalTime.getCheckOut());
        }

        @Test
        @DisplayName("Should modify multiple fields")
        void shouldModifyMultipleFields() {
            arrivalTime.setId(999L);
            arrivalTime.setCheckIn(LocalTime.of(13, 0));
            arrivalTime.setCheckOut(LocalTime.of(10, 0));

            assertAll(
                    () -> assertEquals(999L, arrivalTime.getId()),
                    () -> assertEquals(LocalTime.of(13, 0), arrivalTime.getCheckIn()),
                    () -> assertEquals(LocalTime.of(10, 0), arrivalTime.getCheckOut())
            );
        }
    }

    @Nested
    @DisplayName("Relationship tests")
    class RelationshipTests {

        @Test
        @DisplayName("ArrivalTime can be linked to Hotel")
        void arrivalTime_canBeLinkedToHotel() {
            Hotel hotel = Hotel.builder()
                    .name("Test Hotel")
                    .arrivalTime(arrivalTime)
                    .build();

            assertAll(
                    () -> assertNotNull(hotel.getArrivalTime()),
                    () -> assertEquals(arrivalTime, hotel.getArrivalTime()),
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
            ArrivalTime arrivalTime1 = createDefaultArrivalTime();
            ArrivalTime arrivalTime2 = createDefaultArrivalTime();
            ArrivalTime arrivalTime3 = createArrivalTime(LocalTime.of(15, 0), LocalTime.of(12, 0));

            assertAll(
                    () -> assertEquals(arrivalTime1, arrivalTime2),
                    () -> assertEquals(arrivalTime1.hashCode(), arrivalTime2.hashCode()),
                    () -> assertNotEquals(arrivalTime1, arrivalTime3),
                    () -> assertNotEquals(arrivalTime1.hashCode(), arrivalTime3.hashCode())
            );
        }

        @Test
        @DisplayName("Can equal method should work")
        void canEqual_shouldWork() {
            assertAll(
                    () -> assertTrue(arrivalTime.canEqual(createDefaultArrivalTime())),
                    () -> assertFalse(arrivalTime.canEqual(new Object()))
            );
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        ArrivalTime arrivalTimeWithId = ArrivalTime.builder()
                .id(1L)
                .checkIn(LocalTime.of(14, 0))
                .checkOut(LocalTime.of(12, 0))
                .build();

        String toString = arrivalTimeWithId.toString();

        assertAll(
                () -> assertTrue(toString.contains("id=1")),
                () -> assertTrue(toString.contains("checkIn=14:00")),
                () -> assertTrue(toString.contains("checkOut=12:00"))
        );
    }

    @Nested
    @DisplayName("Builder tests")
    class BuilderTests {

        @Test
        @DisplayName("Builder should create entity with minimal fields")
        void builder_withMinimalFields_shouldCreateEntity() {
            ArrivalTime arrivalTime = ArrivalTime.builder()
                    .checkIn(LocalTime.of(14, 0))
                    .build();

            assertAll(
                    () -> assertNotNull(arrivalTime),
                    () -> assertEquals(LocalTime.of(14, 0), arrivalTime.getCheckIn()),
                    () -> assertNull(arrivalTime.getCheckOut()),
                    () -> assertNull(arrivalTime.getId())
            );
        }

        @Test
        @DisplayName("Builder should allow chaining")
        void builder_shouldAllowChaining() {
            ArrivalTime arrivalTime = ArrivalTime.builder()
                    .id(1L)
                    .checkIn(LocalTime.of(15, 0))
                    .checkOut(LocalTime.of(11, 0))
                    .build();

            assertAll(
                    () -> assertEquals(1L, arrivalTime.getId()),
                    () -> assertEquals(LocalTime.of(15, 0), arrivalTime.getCheckIn()),
                    () -> assertEquals(LocalTime.of(11, 0), arrivalTime.getCheckOut())
            );
        }
    }
}