package edu.sst.filmfestivalsubmissionportal.dto;

import edu.sst.filmfestivalsubmissionportal.validation.TrimmedLength;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class FilmmakerProfilePatchRequest {
    @TrimmedLength(min = 2, max = 100) String name;

    @JsonSetter(value = "name", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setName(String name) { this.name = name; }

    public String name() { return name; }

    @Email @TrimmedLength(min = 1, max = 254) @Size(max = 254) String email;

    @JsonSetter(value = "email", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setEmail(String email) { this.email = email; }

    public String email() { return email; }

    @TrimmedLength(min = 5, max = 1000) String bio;

    @JsonSetter(value = "bio", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setBio(String bio) { this.bio = bio; }

    public String bio() { return bio; }

    @Size(max = 10) List<@NotNull @TrimmedLength(min = 1, max = 40) String> tags;

    @JsonSetter(value = "tags", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setTags(List<String> tags) { this.tags = tags; }

    public List<String> tags() { return tags; }
}
