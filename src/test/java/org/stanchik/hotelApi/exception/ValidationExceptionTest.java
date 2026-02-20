package org.stanchik.hotelApi.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ValidationException")
class ValidationExceptionTest {

    @Test
    @DisplayName("should store message")
    void shouldStoreMessage() {
        ValidationException ex = new ValidationException("m");

        assertEquals("m", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    @DisplayName("should store message and cause")
    void shouldStoreMessageAndCause() {
        RuntimeException cause = new RuntimeException("c");
        ValidationException ex = new ValidationException("m", cause);

        assertEquals("m", ex.getMessage());
        assertSame(cause, ex.getCause());
    }
}
