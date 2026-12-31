package edu.sst.filmfestivalsubmissionportal.dto;

import edu.sst.filmfestivalsubmissionportal.validation.TrimmedLength;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class FilmEntryPatchRequest {
    @TrimmedLength(min = 2, max = 100) String title;

    @JsonSetter(value = "title", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setTitle(String title) { this.title = title; }

    public String title() { return title; }

    @TrimmedLength(min = 5, max = 1000) String synopsis;

    @JsonSetter(value = "synopsis", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public String synopsis() { return synopsis; }

    @Size(max = 10) List<@NotNull @TrimmedLength(min = 1, max = 40) String> tags;

    @JsonSetter(value = "tags", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setTags(List<String> tags) { this.tags = tags; }

    public List<String> tags() { return tags; }

    @Positive Long ownerId;

    @JsonSetter(value = "ownerId", nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public Long ownerId() { return ownerId; }
}
