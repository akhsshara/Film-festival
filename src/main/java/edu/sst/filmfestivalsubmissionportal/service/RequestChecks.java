package edu.sst.filmfestivalsubmissionportal.service;

import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
class RequestChecks {
    private final Validator validator;

    RequestChecks(Validator validator) {
        this.validator = validator;
    }

    void validate(Object request) {
        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .sorted().collect(Collectors.joining(", "));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    static String text(String value) {
        return value == null ? null : value.trim();
    }

    static String lower(String value) {
        return text(value).toLowerCase(Locale.ROOT);
    }

    static Set<String> tags(Set<String> values) {
        return values.stream().map(RequestChecks::lower).collect(Collectors.toSet());
    }

    static ResponseStatusException missing(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
