package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record FilmmakerProfilePatchRequest(@Size(max = 255) String name, @Email @Size(max = 255) String email,
        @Size(max = 2000) String bio, Set<@NotBlank @Size(max = 255) String> tags) {}
