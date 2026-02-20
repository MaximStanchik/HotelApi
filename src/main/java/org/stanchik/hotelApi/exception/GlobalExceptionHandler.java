package org.stanchik.hotelApi.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.stanchik.hotelApi.constant.exception.GlobalExceptionLogMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.stanchik.hotelApi.dto.response.ErrorResponseDTO;
import org.stanchik.hotelApi.util.MessageUtil;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageUtil messageUtil;

    private ResponseEntity<ErrorResponseDTO> createErrorResponse(String message, HttpStatus status, WebRequest request, List<String> errors) {
        String safeMessage = message != null ? message : "Internal server error";

        String template = status != null && status.is5xxServerError()
                ? GlobalExceptionLogMessage.HANDLED_5XX
                : GlobalExceptionLogMessage.HANDLED_4XX;

        log.info(msg(template), "", status.value(), safePath(request), safeMessage);

        ErrorResponseDTO error = new ErrorResponseDTO(
                safeMessage,
                status.value(),
                errors != null ? errors : List.of(safeMessage),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(error, status);
    }

    private String msg(String templateOrKey) {
        if (templateOrKey == null) {
            return null;
        }

        if (messageUtil == null) {
            return templateOrKey;
        }

        boolean looksLikeKey = templateOrKey.startsWith("{") && templateOrKey.endsWith("}");
        if (!looksLikeKey) {
            return templateOrKey;
        }

        String resolved = messageUtil.get(templateOrKey);
        return resolved != null ? resolved : templateOrKey;
    }

    private static String safePath(WebRequest request) {
        return request != null ? request.getDescription(false) : "n/a";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Resource not found";
        return createErrorResponse(message, HttpStatus.NOT_FOUND, request, List.of(message));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleEntityNotFound(EntityNotFoundException ex, WebRequest request) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Entity not found";
        return createErrorResponse(message, HttpStatus.NOT_FOUND, request, List.of(message));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(ValidationException ex, WebRequest request) {
        String details = ex.getMessage() != null ? ex.getMessage() : "Validation failed";
        return createErrorResponse("Validation failed", HttpStatus.BAD_REQUEST, request, List.of(details));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        errors.addAll(
                ex.getBindingResult()
                        .getGlobalErrors()
                        .stream()
                        .map(error -> error.getDefaultMessage())
                        .collect(Collectors.toList())
        );

        return createErrorResponse("Validation failed", HttpStatus.BAD_REQUEST, request, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.toList());

        return createErrorResponse("Validation failed", HttpStatus.BAD_REQUEST, request, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, WebRequest request) {
        String message = "Malformed or missing request body";
        return createErrorResponse(message, HttpStatus.BAD_REQUEST, request, List.of(message));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String parameterName = ex.getName();
        Object value = ex.getValue();

        String details = value == null
                ? "Invalid value for param '" + parameterName + "'"
                : "Invalid value for param '" + parameterName + "': " + value;

        return createErrorResponse("Invalid request", HttpStatus.BAD_REQUEST, request, List.of(details));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponseDTO> handleMissingServletRequestParameter(MissingServletRequestParameterException ex, WebRequest request) {
        String parameterName = ex.getParameterName();
        String details = "Required request parameter '" + parameterName + "' is not present";
        return createErrorResponse("Invalid request", HttpStatus.BAD_REQUEST, request, List.of(details));
    }

    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<ErrorResponseDTO> handleServletRequestBinding(ServletRequestBindingException ex, WebRequest request) {
        String details = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        return createErrorResponse("Invalid request", HttpStatus.BAD_REQUEST, request, List.of(details));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, WebRequest request) {
        String message = "Method not allowed";
        String details = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        return createErrorResponse(message, HttpStatus.METHOD_NOT_ALLOWED, request, List.of(details));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoResourceFound(NoResourceFoundException ex, WebRequest request) {
        String message = "Not found";
        String details = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        return createErrorResponse(message, HttpStatus.NOT_FOUND, request, List.of(details));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Invalid request";
        return createErrorResponse("Invalid request", HttpStatus.BAD_REQUEST, request, List.of(message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGlobalException(Exception ex, WebRequest request) {
        String details = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        log.error(msg(GlobalExceptionLogMessage.HANDLED_5XX), ex.getClass().getSimpleName(), HttpStatus.INTERNAL_SERVER_ERROR.value(), safePath(request), details, ex);
        return createErrorResponse("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR, request, List.of(details));
    }
}