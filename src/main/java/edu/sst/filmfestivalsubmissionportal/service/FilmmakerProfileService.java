package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.*;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        var profile = new FilmmakerProfile();
        apply(profile, request.name(), request.email(), request.bio(), request.tags());
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse findAll(int page, int size) {
        return FilmmakerProfilePageResponse.from(repository.findAll(page(page, size)).map(this::response));
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) { return response(get(id)); }

    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        checks.validate(request);
        var profile = get(id);
        apply(profile, request.name(), request.email(), request.bio(), request.tags());
        return response(save(profile));
    }

    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        checks.validate(request);
        var profile = get(id);
        apply(profile, request.name() == null ? profile.getName() : request.name(),
                request.email() == null ? profile.getEmail() : request.email(),
                request.bio() == null ? profile.getBio() : request.bio(),
                request.tags() == null ? profile.getTags() : request.tags());
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse searchByTag(String tag, int page, int size) {
        checkTag(tag);
        return FilmmakerProfilePageResponse.from(repository.findDistinctByTag(tag.trim(), page(page, size))
                .map(this::response));
    }

    private FilmmakerProfile get(Long id) {
        return repository.findById(id).orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }

    private void apply(FilmmakerProfile profile, String name, String email, String bio, Collection<String> tags) {
        String normalizedEmail = lower(email);
        repository.findByEmailIgnoreCase(normalizedEmail).ifPresent(existing -> {
            if (!existing.getId().equals(profile.getId())) throw new DuplicateFilmmakerProfileEmailException();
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
            throw new DuplicateFilmmakerProfileEmailException(e);
        }
    }

    private FilmmakerProfileResponse response(FilmmakerProfile p) {
        return new FilmmakerProfileResponse(p.getId(), p.getName(), p.getEmail(), p.getBio(), Set.copyOf(p.getTags()));
    }

    static void checkTag(String tag) {
        if (tag == null || tag.trim().isEmpty() || tag.trim().length() > 40) {
            throw new InvalidRequestException(Map.of("tag", "must contain 1 to 40 characters after trimming"));
        }
    }
}
