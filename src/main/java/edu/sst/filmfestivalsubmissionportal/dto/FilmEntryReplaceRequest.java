package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record FilmEntryReplaceRequest(@NotBlank @Size(max = 255) String title, @Size(max = 4000) String synopsis,
        @NotEmpty Set<@NotBlank @Size(max = 255) String> tags, @NotNull @Positive Long ownerId) {}
