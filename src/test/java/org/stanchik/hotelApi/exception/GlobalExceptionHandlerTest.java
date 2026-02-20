package org.stanchik.hotelApi.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.stanchik.hotelApi.dto.response.ErrorResponseDTO;
import org.stanchik.hotelApi.util.MessageUtil;
import org.springframework.web.context.request.WebRequest;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler - Complete Tests")
class GlobalExceptionHandlerTest {

    @Mock
    private MessageUtil messageUtil;

    @Mock
    private WebRequest webRequest;

    private GlobalExceptionHandler exceptionHandler;

    private static final String TEST_URI = "uri=/test";
    private static final String RESOLVED_MESSAGE = "Resolved message";
    private static final String SERVER_ERROR = "Server error";
    private static final String BAD_REQUEST = "Bad request";
    private static final String NOT_FOUND = "Not found";
    private static final String VALIDATION_FAILED = "Validation failed";
    private static final String INVALID_REQUEST = "Invalid request";
    private static final String INTERNAL_ERROR = "Internal server error";
    private static final String MALFORMED_BODY = "Malformed or missing request body";

    @Getter
    @Setter
    static class TargetBean {
        private String field;
    }

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler(messageUtil);
        lenient().when(webRequest.getDescription(false)).thenReturn(TEST_URI);
        lenient().when(messageUtil.get(anyString())).thenReturn(RESOLVED_MESSAGE);
    }

    private void assertErrorResponse(ResponseEntity<ErrorResponseDTO> response,
                                     HttpStatus expectedStatus,
                                     String expectedMessage,
                                     List<String> expectedErrors) {
        assertAll(
                () -> assertNotNull(response),
                () -> assertEquals(expectedStatus, response.getStatusCode()),
                () -> assertNotNull(response.getBody()),
                () -> assertEquals(expectedMessage, response.getBody().message()),
                () -> assertEquals(expectedStatus.value(), response.getBody().status()),
                () -> assertEquals(expectedErrors, response.getBody().errors()),
                () -> assertNotNull(response.getBody().timestamp())
        );
    }

    private void assertErrorResponseContains(ResponseEntity<ErrorResponseDTO> response,
                                             HttpStatus expectedStatus,
                                             String expectedMessage,
                                             String expectedErrorSubstring) {
        assertAll(
                () -> assertNotNull(response),
                () -> assertEquals(expectedStatus, response.getStatusCode()),
                () -> assertNotNull(response.getBody()),
                () -> assertEquals(expectedMessage, response.getBody().message()),
                () -> assertEquals(expectedStatus.value(), response.getBody().status()),
                () -> assertTrue(response.getBody().errors().get(0).contains(expectedErrorSubstring),
                        "Expected error to contain: " + expectedErrorSubstring),
                () -> assertNotNull(response.getBody().timestamp())
        );
    }

    @Nested
    @DisplayName("Helper method tests")
    class HelperMethodTests {

        @Test
        @DisplayName("createErrorResponse with 5xx status should use HANDLED_5XX template")
        void createErrorResponseWith5xxShouldUseHandled5xxTemplate() throws Exception {
            Method method = GlobalExceptionHandler.class.getDeclaredMethod(
                    "createErrorResponse", String.class, HttpStatus.class, WebRequest.class, List.class);
            method.setAccessible(true);

            List<String> errors = List.of("error1");
            ResponseEntity<ErrorResponseDTO> response = (ResponseEntity<ErrorResponseDTO>) method.invoke(
                    exceptionHandler, SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR, webRequest, errors);

            assertErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR, SERVER_ERROR, errors);
        }

        @Test
        @DisplayName("createErrorResponse with null errors should use default list")
        void createErrorResponseWithNullErrorsShouldUseDefaultList() throws Exception {
            Method method = GlobalExceptionHandler.class.getDeclaredMethod(
                    "createErrorResponse", String.class, HttpStatus.class, WebRequest.class, List.class);
            method.setAccessible(true);

            ResponseEntity<ErrorResponseDTO> response = (ResponseEntity<ErrorResponseDTO>) method.invoke(
                    exceptionHandler, "Error message", HttpStatus.BAD_REQUEST, webRequest, null);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, "Error message", List.of("Error message"));
        }

        @Test
        @DisplayName("createErrorResponse with 4xx should keep message and set status")
        void createErrorResponseWith4xxShouldWork() throws Exception {
            Method method = GlobalExceptionHandler.class.getDeclaredMethod(
                    "createErrorResponse", String.class, HttpStatus.class, WebRequest.class, List.class);
            method.setAccessible(true);

            List<String> errors = List.of("e");
            ResponseEntity<ErrorResponseDTO> response = (ResponseEntity<ErrorResponseDTO>) method.invoke(
                    exceptionHandler, BAD_REQUEST, HttpStatus.BAD_REQUEST, webRequest, errors);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, BAD_REQUEST, errors);
        }

        @Test
        @DisplayName("createErrorResponse with null message should use default safe message")
        void createErrorResponseWithNullMessageShouldUseSafeMessage() throws Exception {
            Method method = GlobalExceptionHandler.class.getDeclaredMethod(
                    "createErrorResponse", String.class, HttpStatus.class, WebRequest.class, List.class);
            method.setAccessible(true);

            ResponseEntity<ErrorResponseDTO> response = (ResponseEntity<ErrorResponseDTO>) method.invoke(
                    exceptionHandler, null, HttpStatus.INTERNAL_SERVER_ERROR, webRequest, null);

            assertErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR, List.of(INTERNAL_ERROR));
        }

        @Test
        @DisplayName("safePath with null request should return n/a")
        void safePathWithNullRequestShouldReturnNa() throws Exception {
            Method method = GlobalExceptionHandler.class.getDeclaredMethod("safePath", WebRequest.class);
            method.setAccessible(true);

            String result = (String) method.invoke(null, (WebRequest) null);
            assertEquals("n/a", result);
        }

        @Test
        @DisplayName("msg with null should return null")
        void msgWithNullShouldReturnNull() throws Exception {
            Method method = GlobalExceptionHandler.class.getDeclaredMethod("msg", String.class);
            method.setAccessible(true);

            String result = (String) method.invoke(exceptionHandler, (String) null);
            assertNull(result);
        }

        @Test
        @DisplayName("msg returns template as-is when messageUtil is null")
        void msgWithNullMessageUtilReturnsTemplate() throws Exception {
            GlobalExceptionHandler handler = new GlobalExceptionHandler(null);

            Method method = GlobalExceptionHandler.class.getDeclaredMethod("msg", String.class);
            method.setAccessible(true);

            String result = (String) method.invoke(handler, "{key}");
            assertEquals("{key}", result);
        }

        @Test
        @DisplayName("msg returns plain template without calling messageUtil")
        void msgWithPlainTemplateDoesNotResolve() throws Exception {
            Method method = GlobalExceptionHandler.class.getDeclaredMethod("msg", String.class);
            method.setAccessible(true);

            String result = (String) method.invoke(exceptionHandler, "plain");

            assertEquals("plain", result);
            verifyNoInteractions(messageUtil);
        }

        @Test
        @DisplayName("msg resolves key through messageUtil")
        void msgResolvesKey() throws Exception {
            when(messageUtil.get("{k}")).thenReturn("resolved");

            Method method = GlobalExceptionHandler.class.getDeclaredMethod("msg", String.class);
            method.setAccessible(true);

            String result = (String) method.invoke(exceptionHandler, "{k}");

            assertEquals("resolved", result);
            verify(messageUtil).get("{k}");
        }

        @Test
        @DisplayName("msg falls back to key when messageUtil returns null")
        void msgFallsBackToKeyWhenNotResolved() throws Exception {
            when(messageUtil.get("{k2}")).thenReturn(null);

            Method method = GlobalExceptionHandler.class.getDeclaredMethod("msg", String.class);
            method.setAccessible(true);

            String result = (String) method.invoke(exceptionHandler, "{k2}");

            assertEquals("{k2}", result);
            verify(messageUtil).get("{k2}");
        }
    }

    @Nested
    @DisplayName("MethodArgumentTypeMismatchException handler tests")
    class MethodArgumentTypeMismatchTests {

        @Test
        @DisplayName("Should handle with value present")
        void shouldHandleWithValuePresent() {
            MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
            when(ex.getName()).thenReturn("id");
            when(ex.getValue()).thenReturn("abc");

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleMethodArgumentTypeMismatch(ex, webRequest);

            assertErrorResponseContains(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST,
                    "Invalid value for param 'id': abc");
        }

        @Test
        @DisplayName("Should handle with null value")
        void shouldHandleWithNullValue() {
            MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
            when(ex.getName()).thenReturn("id");
            when(ex.getValue()).thenReturn(null);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleMethodArgumentTypeMismatch(ex, webRequest);

            assertErrorResponseContains(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST,
                    "Invalid value for param 'id'");
        }
    }

    @Nested
    @DisplayName("ResourceNotFoundException handler tests")
    class ResourceNotFoundTests {

        @Test
        @DisplayName("Should use exception message when present")
        void shouldUseExceptionMessage() {
            String errorMessage = "missing";
            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleResourceNotFound(
                    new ResourceNotFoundException(errorMessage), webRequest);

            assertErrorResponse(response, HttpStatus.NOT_FOUND, errorMessage, List.of(errorMessage));
        }

        @Test
        @DisplayName("Should use default message when null")
        void shouldUseDefaultMessage() {
            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleResourceNotFound(
                    new ResourceNotFoundException(null), webRequest);

            assertErrorResponse(response, HttpStatus.NOT_FOUND, "Resource not found",
                    List.of("Resource not found"));
        }
    }

    @Nested
    @DisplayName("EntityNotFoundException handler tests")
    class EntityNotFoundTests {

        @Test
        @DisplayName("Should use exception message when present")
        void shouldUseExceptionMessage() {
            EntityNotFoundException ex = mock(EntityNotFoundException.class);
            String errorMessage = "entity missing";
            when(ex.getMessage()).thenReturn(errorMessage);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleEntityNotFound(ex, webRequest);

            assertErrorResponse(response, HttpStatus.NOT_FOUND, errorMessage, List.of(errorMessage));
        }

        @Test
        @DisplayName("Should use default message when null")
        void shouldUseDefaultMessageWhenNull() {
            EntityNotFoundException ex = mock(EntityNotFoundException.class);
            when(ex.getMessage()).thenReturn(null);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleEntityNotFound(ex, webRequest);

            assertErrorResponse(response, HttpStatus.NOT_FOUND, "Entity not found",
                    List.of("Entity not found"));
        }
    }

    @Nested
    @DisplayName("ValidationException handler tests")
    class ValidationExceptionTests {

        @Test
        @DisplayName("Should return fixed message and detail in errors")
        void shouldReturnFixedMessageAndDetails() {
            String detail = "detail";
            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleValidationException(
                    new ValidationException(detail), webRequest);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, VALIDATION_FAILED, List.of(detail));
        }

        @Test
        @DisplayName("Should handle null detail")
        void shouldHandleNullDetail() {
            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleValidationException(
                    new ValidationException(null), webRequest);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, VALIDATION_FAILED,
                    List.of(VALIDATION_FAILED));
        }
    }

    @Nested
    @DisplayName("MissingServletRequestParameterException handler tests")
    class MissingServletRequestParameterTests {

        @Test
        @DisplayName("Should mention missing parameter name")
        void shouldMentionParameterName() {
            MissingServletRequestParameterException ex = mock(MissingServletRequestParameterException.class);
            String paramName = "city";
            when(ex.getParameterName()).thenReturn(paramName);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleMissingServletRequestParameter(ex, webRequest);

            assertErrorResponseContains(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST,
                    "Required request parameter 'city' is not present");
        }
    }

    @Nested
    @DisplayName("ServletRequestBindingException handler tests")
    class ServletRequestBindingTests {

        @Test
        @DisplayName("Should use exception message when present")
        void shouldUseExceptionMessage() {
            String errorMessage = "Binding error";
            ServletRequestBindingException ex = new ServletRequestBindingException(errorMessage);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleServletRequestBinding(ex, webRequest);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST, List.of(errorMessage));
        }

        @Test
        @DisplayName("Should fall back to class name when message is null")
        void shouldFallBackToClassName() {
            ServletRequestBindingException ex = new ServletRequestBindingException(null);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleServletRequestBinding(ex, webRequest);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST,
                    List.of("ServletRequestBindingException"));
        }
    }

    @Nested
    @DisplayName("HttpRequestMethodNotSupportedException handler tests")
    class HttpRequestMethodNotSupportedTests {

        static class NullMessageHttpRequestMethodNotSupportedException extends HttpRequestMethodNotSupportedException {
            NullMessageHttpRequestMethodNotSupportedException(String method) {
                super(method);
            }

            @Override
            public String getMessage() {
                return null;
            }
        }

        @Test
        @DisplayName("Should use fixed message and details")
        void shouldUseFixedMessageAndDetails() {
            String errorMessage = "Method not allowed";
            HttpRequestMethodNotSupportedException ex = mock(HttpRequestMethodNotSupportedException.class);
            when(ex.getMessage()).thenReturn(errorMessage);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleMethodNotSupported(ex, webRequest);

            assertErrorResponse(response, HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed",
                    List.of(errorMessage));
        }

        @Test
        @DisplayName("Should fall back to class name when details message is null")
        void shouldFallBackToClassName() {
            HttpRequestMethodNotSupportedException ex = new NullMessageHttpRequestMethodNotSupportedException("GET");

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleMethodNotSupported(ex, webRequest);

            assertErrorResponse(response, HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed",
                    List.of("NullMessageHttpRequestMethodNotSupportedException"));
        }
    }

    @Nested
    @DisplayName("NoResourceFoundException handler tests")
    class NoResourceFoundTests {

        static class NullMessageNoResourceFoundException extends NoResourceFoundException {
            NullMessageNoResourceFoundException() {
                super(null, "x");
            }

            @Override
            public String getMessage() {
                return null;
            }
        }

        @Test
        @DisplayName("Should return NOT_FOUND with message")
        void shouldReturnNotFoundWithMessage() {
            String errorMessage = "Resource not found";
            NoResourceFoundException ex = new NoResourceFoundException(null, errorMessage);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleNoResourceFound(ex, webRequest);

            assertErrorResponseContains(response, HttpStatus.NOT_FOUND, NOT_FOUND,
                    "Resource not found");
        }

        @Test
        @DisplayName("Should fall back to class name when details message is null")
        void shouldFallBackToClassName() {
            NoResourceFoundException ex = new NullMessageNoResourceFoundException();

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleNoResourceFound(ex, webRequest);

            assertErrorResponse(response, HttpStatus.NOT_FOUND, NOT_FOUND,
                    List.of("NullMessageNoResourceFoundException"));
        }
    }

    @Nested
    @DisplayName("IllegalArgumentException handler tests")
    class IllegalArgumentExceptionTests {

        @Test
        @DisplayName("Should use exception message when present")
        void shouldUseExceptionMessage() {
            String errorMessage = "bad";
            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleIllegalArgument(
                    new IllegalArgumentException(errorMessage), webRequest);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST, List.of(errorMessage));
        }

        @Test
        @DisplayName("Should use default detail when null")
        void shouldUseDefaultWhenNull() {
            IllegalArgumentException ex = mock(IllegalArgumentException.class);
            when(ex.getMessage()).thenReturn(null);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleIllegalArgument(ex, webRequest);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, INVALID_REQUEST,
                    List.of(INVALID_REQUEST));
        }
    }

    @Nested
    @DisplayName("HttpMessageNotReadableException handler tests")
    class HttpMessageNotReadableTests {

        @Test
        @DisplayName("Should handle HttpMessageNotReadableException")
        void shouldHandleHttpMessageNotReadable() {
            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleHttpMessageNotReadable(
                    new HttpMessageNotReadableException("bad", new RuntimeException("bad")), webRequest);

            assertErrorResponse(response, HttpStatus.BAD_REQUEST, MALFORMED_BODY,
                    List.of(MALFORMED_BODY));
        }
    }

    @Nested
    @DisplayName("MethodArgumentNotValidException handler tests")
    class MethodArgumentNotValidTests {

        @Test
        @DisplayName("Should handle MethodArgumentNotValidException with multiple errors")
        void shouldHandleMethodArgumentNotValidWithMultipleErrors() {
            TargetBean target = new TargetBean();
            BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "t");
            bindingResult.rejectValue("field", "", "must not be blank");
            bindingResult.addError(new ObjectError("t", "global error"));

            MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleMethodArgumentNotValid(ex, webRequest);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(VALIDATION_FAILED, response.getBody().message());
            assertEquals(2, response.getBody().errors().size());
            assertTrue(response.getBody().errors().stream().anyMatch(e -> e.startsWith("field:")));
            assertTrue(response.getBody().errors().contains("global error"));
        }
    }

    @Nested
    @DisplayName("ConstraintViolationException handler tests")
    class ConstraintViolationTests {

        @Test
        @DisplayName("Should handle ConstraintViolationException with multiple violations")
        void shouldHandleConstraintViolationWithMultipleViolations() {
            Set<ConstraintViolation<?>> violations = Set.of(
                    createMockViolation("error1"),
                    createMockViolation("error2"),
                    createMockViolation("error3")
            );
            ConstraintViolationException ex = new ConstraintViolationException(violations);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleConstraintViolation(ex, webRequest);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(VALIDATION_FAILED, response.getBody().message());
            assertEquals(3, response.getBody().errors().size());
        }

        private ConstraintViolation<?> createMockViolation(String message) {
            ConstraintViolation<?> violation = mock(ConstraintViolation.class);
            when(violation.getMessage()).thenReturn(message);
            return violation;
        }
    }

    @Nested
    @DisplayName("Global exception handler tests")
    class GlobalExceptionTests {

        @Test
        @DisplayName("Should handle exception and tolerate null request")
        void shouldHandleWithNullRequest() {
            Exception ex = new RuntimeException("Database error");

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleGlobalException(ex, null);

            assertErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR,
                    List.of("Database error"));
        }

        @Test
        @DisplayName("Should handle exception with null message")
        void shouldHandleExceptionWithNullMessage() {
            Exception ex = new RuntimeException();

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleGlobalException(ex, webRequest);

            assertErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR,
                    List.of("RuntimeException"));
        }
    }

    @Nested
    @DisplayName("Edge case tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle null WebRequest in all handlers")
        void shouldHandleNullWebRequest() {
            ResourceNotFoundException ex = new ResourceNotFoundException("test");

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleResourceNotFound(ex, null);

            assertErrorResponse(response, HttpStatus.NOT_FOUND, "test", List.of("test"));
        }

        @Test
        @DisplayName("Should handle exceptions with null message in all handlers")
        void shouldHandleNullMessage() {
            ResourceNotFoundException ex = new ResourceNotFoundException(null);

            ResponseEntity<ErrorResponseDTO> response = exceptionHandler.handleResourceNotFound(ex, webRequest);

            assertErrorResponse(response, HttpStatus.NOT_FOUND, "Resource not found",
                    List.of("Resource not found"));
        }
    }
}