package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedLength;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class FilmmakerProfileController {
    private final FilmmakerProfileService service;

    public FilmmakerProfileController(FilmmakerProfileService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmmakerProfileResponse create(@Valid @RequestBody FilmmakerProfileCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public FilmmakerProfilePageResponse findAll(@RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.findAll(page, size);
    }

    @GetMapping("/{id}")
    public FilmmakerProfileResponse findById(@PathVariable @Positive Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public FilmmakerProfileResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody FilmmakerProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmmakerProfileResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody FilmmakerProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public FilmmakerProfilePageResponse searchByTag(@RequestParam @NotBlank @TrimmedLength(min = 1, max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.searchByTag(tag, page, size);
    }
}
