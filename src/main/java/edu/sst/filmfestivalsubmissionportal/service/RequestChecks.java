package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import jakarta.validation.Validator;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Component
class RequestChecks {
    private final Validator validator;

    RequestChecks(Validator validator) { this.validator = validator; }

    void validate(Object request) {
        var errors = new TreeMap<String, String>();
        validator.validate(request).forEach(v ->
                errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
        if (!errors.isEmpty()) throw new InvalidRequestException(errors);
    }

    static Pageable page(int page, int size) {
        if (page < 0) throw new InvalidRequestException(Map.of("page", "must be at least 0"));
        if (size < 1 || size > 100) {
            throw new InvalidRequestException(Map.of("size", "must be between 1 and 100"));
        }
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    static String text(String value) { return value == null ? null : value.trim(); }
    static String lower(String value) { return text(value).toLowerCase(Locale.ROOT); }
    static Set<String> tags(Collection<String> values) {
        return values.stream().map(RequestChecks::lower).collect(Collectors.toSet());
    }
}
