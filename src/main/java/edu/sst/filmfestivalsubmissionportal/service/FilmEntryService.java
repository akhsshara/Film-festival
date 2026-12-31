package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;
import static edu.sst.filmfestivalsubmissionportal.service.RequestChecks.*;

@Service
@Transactional
public class FilmEntryService {
    private final FilmEntryRepository repository;
    private final FilmmakerProfileRepository profiles;
    private final RequestChecks checks;

    public FilmEntryService(FilmEntryRepository repository, FilmmakerProfileRepository profiles,
                            RequestChecks checks) {
        this.repository = repository;
        this.profiles = profiles;
        this.checks = checks;
    }

    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        checks.validate(request);
        FilmEntry entry = new FilmEntry();
        apply(entry, request.title(), request.synopsis(), request.tags(), request.ownerId());
        return response(repository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        return response(get(id));
    }

    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        checks.validate(request);
        FilmEntry entry = get(id);
        apply(entry, request.title(), request.synopsis(), request.tags(), request.ownerId());
        return response(repository.save(entry));
    }

    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        checks.validate(request);
        FilmEntry entry = get(id);
        var merged = new FilmEntryReplaceRequest(
                request.title() == null ? entry.getTitle() : request.title(),
                request.synopsis() == null ? entry.getSynopsis() : request.synopsis(),
                request.tags() == null ? entry.getTags() : request.tags(),
                request.ownerId() == null ? entry.getOwner().getId() : request.ownerId());
        checks.validate(merged);
        apply(entry, merged.title(), merged.synopsis(), merged.tags(), merged.ownerId());
        return response(repository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }
        return repository.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        owner(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }

    private FilmEntry get(Long id) {
        return repository.findById(id).orElseThrow(() -> missing("Listing not found"));
    }

    private FilmmakerProfile owner(Long id) {
        return profiles.findById(id).orElseThrow(() -> missing("Profile not found"));
    }

    private void apply(FilmEntry entry, String title, String synopsis, Set<String> tags, Long ownerId) {
        FilmmakerProfile profile = owner(ownerId);
        entry.setTitle(text(title));
        entry.setSynopsis(text(synopsis));
        entry.setTags(tags(tags));
        entry.setOwner(profile);
    }

    private FilmEntryResponse response(FilmEntry entry) {
        return new FilmEntryResponse(entry.getId(), entry.getTitle(), entry.getSynopsis(),
                Set.copyOf(entry.getTags()), entry.getOwner().getId());
    }
}
