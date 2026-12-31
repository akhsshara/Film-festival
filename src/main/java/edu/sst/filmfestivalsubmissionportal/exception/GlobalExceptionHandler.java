package edu.sst.filmfestivalsubmissionportal.exception;

import edu.sst.filmfestivalsubmissionportal.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(FilmmakerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmmakerProfileNotFound(
            FilmmakerProfileNotFoundException e, HttpServletRequest request) {
        return error(404, e.getMessage(), request, Map.of());
    }

    @ExceptionHandler(FilmEntryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmEntryNotFound(
            FilmEntryNotFoundException e, HttpServletRequest request) {
        return error(404, e.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateFilmmakerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateFilmmakerProfileEmail(
            DuplicateFilmmakerProfileEmailException e, HttpServletRequest request) {
        return error(409, e.getMessage(), request, Map.of("email", "already belongs to another profile"));
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException e, HttpServletRequest request) {
        return error(400, e.getMessage(), request, e.getErrors());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException e, HttpServletRequest request) {
        var errors = new TreeMap<String, String>();
        for (FieldError field : e.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(field.getField(), field.getDefaultMessage());
        }
        return error(400, "Validation failed", request, errors);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            HandlerMethodValidationException e, HttpServletRequest request) {
        var errors = new TreeMap<String, String>();
        e.getParameterValidationResults().forEach(result -> {
            String name = result.getMethodParameter().getParameterName();
            for (MessageSourceResolvable message : result.getResolvableErrors()) {
                errors.putIfAbsent(name == null ? "parameter" : name, message.getDefaultMessage());
            }
        });
        return error(400, "Validation failed", request, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            ConstraintViolationException e, HttpServletRequest request) {
        var errors = new TreeMap<String, String>();
        e.getConstraintViolations().forEach(v -> errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
        return error(400, "Validation failed", request, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedRequest(HttpMessageNotReadableException e, HttpServletRequest request) {
        return error(400, "Malformed or invalid request body", request, Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMalformedRequest(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        return error(400, "Invalid parameter type", request, Map.of(e.getName(), "invalid value"));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMalformedRequest(MissingServletRequestParameterException e, HttpServletRequest request) {
        return error(400, "Missing required parameter", request, Map.of(e.getParameterName(), "is required"));
    }

    @ExceptionHandler({HttpRequestMethodNotSupportedException.class, HttpMediaTypeNotSupportedException.class,
            HttpMediaTypeNotAcceptableException.class, NoHandlerFoundException.class,
            NoResourceFoundException.class, ErrorResponseException.class})
    public ResponseEntity<ErrorResponse> handleFrameworkError(Exception e, HttpServletRequest request) {
        var response = (org.springframework.web.ErrorResponse) e;
        int status = response.getStatusCode().value();
        HttpStatus known = HttpStatus.resolve(status);
        String message = known == null ? "Request failed" : known.getReasonPhrase();
        return ResponseEntity.status(status).headers(response.getHeaders())
                .body(new ErrorResponse(status, message, request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(Exception e, HttpServletRequest request) {
        log.error("Unexpected error handling {}", request.getRequestURI(), e);
        return error(500, "Internal server error", request, Map.of());
    }

    private ResponseEntity<ErrorResponse> error(int status, String message, HttpServletRequest request,
            Map<String, String> errors) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, message, request.getRequestURI(), errors));
    }
}
