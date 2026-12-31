package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static edu.sst.filmfestivalsubmissionportal.service.RequestChecks.*;

@Service
@Transactional
public class FilmmakerProfileService {
    private final FilmmakerProfileRepository repository;
    private final RequestChecks checks;

    public FilmmakerProfileService(FilmmakerProfileRepository repository, RequestChecks checks) {
        this.repository = repository;
        this.checks = checks;
    }

    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        checks.validate(request);
        FilmmakerProfile profile = new FilmmakerProfile();
        apply(profile, request.name(), request.email(), request.bio(), request.tags());
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        return response(get(id));
    }

    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        checks.validate(request);
        FilmmakerProfile profile = get(id);
        apply(profile, request.name(), request.email(), request.bio(), request.tags());
        return response(save(profile));
    }

    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        checks.validate(request);
        FilmmakerProfile profile = get(id);
        var merged = new FilmmakerProfileReplaceRequest(
                request.name() == null ? profile.getName() : request.name(),
                request.email() == null ? profile.getEmail() : request.email(),
                request.bio() == null ? profile.getBio() : request.bio(),
                request.tags() == null ? profile.getTags() : request.tags());
        checks.validate(merged);
        apply(profile, merged.name(), merged.email(), merged.bio(), merged.tags());
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }
        return repository.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }

    private FilmmakerProfile get(Long id) {
        return repository.findById(id).orElseThrow(() -> missing("Profile not found"));
    }

    private void apply(FilmmakerProfile profile, String name, String email, String bio,
                       java.util.Set<String> tags) {
        String normalizedEmail = lower(email);
        repository.findByEmailIgnoreCase(normalizedEmail).ifPresent(existing -> {
            if (!existing.getId().equals(profile.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
            }
        });
        profile.setName(text(name));
        profile.setEmail(normalizedEmail);
        profile.setBio(text(bio));
        profile.setTags(tags(tags));
    }

    private FilmmakerProfile save(FilmmakerProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists", e);
        }
    }

    private FilmmakerProfileResponse response(FilmmakerProfile p) {
        return new FilmmakerProfileResponse(p.getId(), p.getName(), p.getEmail(), p.getBio(),
                java.util.Set.copyOf(p.getTags()));
    }
}
