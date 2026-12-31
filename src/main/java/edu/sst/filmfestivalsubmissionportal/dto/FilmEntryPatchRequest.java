package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record FilmEntryPatchRequest(@Size(max = 255) String title, @Size(max = 4000) String synopsis,
        Set<@NotBlank @Size(max = 255) String> tags, @Positive Long ownerId) {}
