package edu.sst.filmfestivalsubmissionportal.dto;

import edu.sst.filmfestivalsubmissionportal.validation.TrimmedLength;
import jakarta.validation.constraints.*;
import java.util.List;

public record FilmmakerProfileReplaceRequest(@NotBlank @TrimmedLength(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @TrimmedLength(min = 5, max = 1000) String bio,
        @NotNull @Size(max = 10) List<@NotNull @TrimmedLength(min = 1, max = 40) String> tags) {}
