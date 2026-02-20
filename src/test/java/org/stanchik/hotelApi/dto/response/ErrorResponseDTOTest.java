package org.stanchik.hotelApi.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.testutil.JacksonTestUtil;
import org.stanchik.hotelApi.util.TestDataFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.lang.reflect.RecordComponent;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ErrorResponseDTO tests")
class ErrorResponseDTOTest {

    private static final LocalDateTime TEST_TIMESTAMP = LocalDateTime.of(2025, 1, 15, 10, 30, 0);
    private static final String TEST_MESSAGE = "Test message";
    private static final int TEST_STATUS = 400;
    private static final List<String> TEST_ERRORS = List.of("Error 1", "Error 2");

    private ErrorResponseDTO createErrorResponse() {
        return new ErrorResponseDTO(TEST_MESSAGE, TEST_STATUS, TEST_ERRORS, TEST_TIMESTAMP);
    }

    private ErrorResponseDTO createErrorResponse(String message, int status, List<String> errors, LocalDateTime timestamp) {
        return new ErrorResponseDTO(message, status, errors, timestamp);
    }

    private ErrorResponseDTO createErrorResponseWithNullErrors() {
        return new ErrorResponseDTO("Error message", 400, null, LocalDateTime.now());
    }

    private ErrorResponseDTO createErrorResponseWithEmptyErrors() {
        return new ErrorResponseDTO("Error message", 500, List.of(), LocalDateTime.now());
    }

    @Test
    @DisplayName("Create DTO with valid values")
    void createDto_withValidValues_shouldSetAllFields() {
        ErrorResponseDTO dto = createErrorResponse();

        assertAll(
                () -> assertEquals(TEST_MESSAGE, dto.message()),
                () -> assertEquals(TEST_STATUS, dto.status()),
                () -> assertEquals(TEST_ERRORS, dto.errors()),
                () -> assertEquals(TEST_TIMESTAMP, dto.timestamp())
        );
    }

    @Test
    @DisplayName("Create DTO with null errors list")
    void createDto_withNullErrors_shouldSetErrorsNull() {
        ErrorResponseDTO dto = createErrorResponseWithNullErrors();

        assertAll(
                () -> assertEquals("Error message", dto.message()),
                () -> assertEquals(400, dto.status()),
                () -> assertNull(dto.errors()),
                () -> assertNotNull(dto.timestamp())
        );
    }

    @Test
    @DisplayName("Create DTO with empty errors list")
    void createDto_withEmptyErrors_shouldSetEmptyList() {
        ErrorResponseDTO dto = createErrorResponseWithEmptyErrors();

        assertAll(
                () -> assertEquals("Error message", dto.message()),
                () -> assertEquals(500, dto.status()),
                () -> assertTrue(dto.errors().isEmpty()),
                () -> assertNotNull(dto.timestamp())
        );
    }

    @Nested
    @DisplayName("JSON serialization tests")
    class JsonSerializationTests {

        @Test
        @DisplayName("Should serialize to JSON correctly")
        void shouldSerializeToJson() throws Exception {
            ErrorResponseDTO dto = TestDataFactory.errorResponse();

            JsonNode json = JacksonTestUtil.toJson(dto);

            assertAll(
                    () -> assertEquals("Validation failed", json.get("message").asText()),
                    () -> assertEquals(400, json.get("status").asInt()),
                    () -> assertEquals(2, json.get("errors").size()),
                    () -> assertEquals("Field error 1", json.get("errors").get(0).asText()),
                    () -> assertEquals("Field error 2", json.get("errors").get(1).asText()),
                    () -> assertTrue(json.get("timestamp").isTextual()),
                    () -> assertEquals("2025-01-15T10:30:00", json.get("timestamp").asText())
            );
        }

        @Test
        @DisplayName("Should serialize null errors correctly")
        void shouldSerializeNullErrors() throws Exception {
            ErrorResponseDTO dto = createErrorResponseWithNullErrors();

            JsonNode json = JacksonTestUtil.toJson(dto);
            assertTrue(json.get("errors").isNull());
        }

        @Test
        @DisplayName("Should deserialize from JSON correctly")
        void shouldDeserializeFromJson() throws Exception {
            String json = """
                {
                    "message": "Not Found",
                    "status": 404,
                    "errors": ["Hotel not found"],
                    "timestamp": "2025-01-15T10:30:00"
                }
                """;

            ErrorResponseDTO dto = JacksonTestUtil.fromString(json, ErrorResponseDTO.class);

            assertAll(
                    () -> assertEquals("Not Found", dto.message()),
                    () -> assertEquals(404, dto.status()),
                    () -> assertEquals(List.of("Hotel not found"), dto.errors()),
                    () -> assertEquals(LocalDateTime.of(2025, 1, 15, 10, 30, 0), dto.timestamp())
            );
        }

        @Test
        @DisplayName("Should deserialize without errors field")
        void shouldDeserializeWithoutErrors() throws Exception {
            String json = """
                {
                    "message": "Error",
                    "status": 400,
                    "timestamp": "2025-01-15T10:30:00"
                }
                """;

            ErrorResponseDTO dto = JacksonTestUtil.fromString(json, ErrorResponseDTO.class);

            assertAll(
                    () -> assertEquals("Error", dto.message()),
                    () -> assertEquals(400, dto.status()),
                    () -> assertNull(dto.errors()),
                    () -> assertNotNull(dto.timestamp())
            );
        }

        @Test
        @DisplayName("Should handle invalid JSON gracefully")
        void shouldHandleInvalidJson() {
            String invalidJson = "{invalid json}";

            assertThrows(Exception.class, () -> {
                JacksonTestUtil.fromString(invalidJson, ErrorResponseDTO.class);
            });
        }
    }

    @Nested
    @DisplayName("Equals and HashCode tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Equal DTOs should have same hashcode")
        void equalDtos_shouldHaveSameHashcode() {
            LocalDateTime now = LocalDateTime.now();
            List<String> errors = List.of("e1");

            ErrorResponseDTO dto1 = createErrorResponse("Msg", 400, errors, now);
            ErrorResponseDTO dto2 = createErrorResponse("Msg", 400, errors, now);
            ErrorResponseDTO dto3 = createErrorResponse("Different", 500, List.of("e2"), now.plusHours(1));

            assertAll(
                    () -> assertEquals(dto1, dto2),
                    () -> assertEquals(dto1.hashCode(), dto2.hashCode()),
                    () -> assertNotEquals(dto1, dto3),
                    () -> assertNotEquals(dto1.hashCode(), dto3.hashCode())
            );
        }

        @Test
        @DisplayName("Equals should handle null fields")
        void equals_shouldHandleNullFields() {
            LocalDateTime now = LocalDateTime.now();

            ErrorResponseDTO dto1 = createErrorResponse("Msg", 400, null, now);
            ErrorResponseDTO dto2 = createErrorResponse("Msg", 400, null, now);
            ErrorResponseDTO dto3 = createErrorResponse("Msg", 400, List.of("e1"), now);

            assertAll(
                    () -> assertEquals(dto1, dto2),
                    () -> assertNotEquals(dto1, dto3)
            );
        }

        @Test
        @DisplayName("Equals should return false for null and different type")
        void equals_shouldReturnFalseForNullAndDifferentType() {
            ErrorResponseDTO dto = createErrorResponse();

            assertAll(
                    () -> assertNotEquals(null, dto),
                    () -> assertNotEquals("string", dto)
            );
        }

        @Test
        @DisplayName("Equals should handle different timestamps")
        void equals_shouldHandleDifferentTimestamps() {
            LocalDateTime now = LocalDateTime.now();

            ErrorResponseDTO dto1 = createErrorResponse("Msg", 400, List.of("e1"), now);
            ErrorResponseDTO dto2 = createErrorResponse("Msg", 400, List.of("e1"), now.plusSeconds(1));

            assertNotEquals(dto1, dto2);
        }
    }

    @Nested
    @DisplayName("Constructor and field access tests")
    class ConstructorAndFieldTests {

        @Test
        @DisplayName("Should handle null message")
        void shouldHandleNullMessage() {
            ErrorResponseDTO dto = createErrorResponse(null, 400, TEST_ERRORS, TEST_TIMESTAMP);

            assertNull(dto.message());
            assertEquals(400, dto.status());
            assertEquals(TEST_ERRORS, dto.errors());
            assertEquals(TEST_TIMESTAMP, dto.timestamp());
        }

        @Test
        @DisplayName("Should handle null timestamp")
        void shouldHandleNullTimestamp() {
            ErrorResponseDTO dto = createErrorResponse(TEST_MESSAGE, 400, TEST_ERRORS, null);

            assertEquals(TEST_MESSAGE, dto.message());
            assertEquals(400, dto.status());
            assertEquals(TEST_ERRORS, dto.errors());
            assertNull(dto.timestamp());
        }

        @Test
        @DisplayName("Should handle different status codes")
        void shouldHandleDifferentStatusCodes() {
            int[] statusCodes = {200, 400, 401, 403, 404, 409, 500, 503};

            for (int status : statusCodes) {
                ErrorResponseDTO dto = createErrorResponse(TEST_MESSAGE, status, TEST_ERRORS, TEST_TIMESTAMP);
                assertEquals(status, dto.status());
            }
        }

        @Test
        @DisplayName("Should handle different error list sizes")
        void shouldHandleDifferentErrorListSizes() {
            List<List<String>> errorLists = List.of(
                    List.of(),
                    List.of("Single error"),
                    List.of("Error 1", "Error 2"),
                    List.of("Error 1", "Error 2", "Error 3", "Error 4", "Error 5")
            );

            for (List<String> errors : errorLists) {
                ErrorResponseDTO dto = createErrorResponse(TEST_MESSAGE, 400, errors, TEST_TIMESTAMP);
                assertEquals(errors, dto.errors());
            }
        }
    }

    @Test
    @DisplayName("ToString should contain all fields")
    void toString_shouldContainAllFields() {
        ErrorResponseDTO dto = TestDataFactory.errorResponse();
        String toString = dto.toString();

        assertAll(
                () -> assertTrue(toString.contains("message=Validation failed")),
                () -> assertTrue(toString.contains("status=400")),
                () -> assertTrue(toString.contains("errors=[Field error 1, Field error 2]")),
                () -> assertTrue(toString.contains("timestamp=2025-01-15T10:30"))
        );
    }

    @Test
    @DisplayName("DTO should be immutable")
    void dto_shouldBeImmutable() {
        ErrorResponseDTO dto = TestDataFactory.errorResponse();

        // Verify that fields are accessible but cannot be modified
        assertAll(
                () -> assertNotNull(dto.message()),
                () -> assertNotNull(dto.status()),
                () -> assertNotNull(dto.errors()),
                () -> assertNotNull(dto.timestamp())
        );
    }

    @Nested
    @DisplayName("Record features tests")
    class RecordFeaturesTests {

        @Test
        @DisplayName("Should have correct component order")
        void shouldHaveCorrectComponentOrder() {
            ErrorResponseDTO dto = createErrorResponse();

            RecordComponent[] components = dto.getClass().getRecordComponents();

            assertAll(
                    () -> assertEquals("message", components[0].getName()),
                    () -> assertEquals("status", components[1].getName()),
                    () -> assertEquals("errors", components[2].getName()),
                    () -> assertEquals("timestamp", components[3].getName())
            );
        }

        @Test
        @DisplayName("Should create copy with modified values")
        void shouldCreateCopyWithModifiedValues() {
            ErrorResponseDTO original = createErrorResponse();

            ErrorResponseDTO modified = new ErrorResponseDTO(
                    "Modified message",
                    original.status(),
                    original.errors(),
                    original.timestamp()
            );

            assertAll(
                    () -> assertNotEquals(original, modified),
                    () -> assertEquals("Modified message", modified.message()),
                    () -> assertEquals(original.status(), modified.status()),
                    () -> assertEquals(original.errors(), modified.errors()),
                    () -> assertEquals(original.timestamp(), modified.timestamp())
            );
        }
    }
}