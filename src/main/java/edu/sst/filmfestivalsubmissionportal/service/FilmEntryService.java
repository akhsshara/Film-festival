package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.*;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collection;
import java.util.Set;
import static edu.sst.filmfestivalsubmissionportal.service.RequestChecks.*;

@Service
@Transactional
public class FilmEntryService {
    private final FilmEntryRepository repository;
    private final FilmmakerProfileRepository profiles;
    private final RequestChecks checks;

    public FilmEntryService(FilmEntryRepository repository, FilmmakerProfileRepository profiles, RequestChecks checks) {
        this.repository = repository;
        this.profiles = profiles;
        this.checks = checks;
    }

    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        checks.validate(request);
        var entry = new FilmEntry();
        apply(entry, request.title(), request.synopsis(), request.tags(), request.ownerId());
        return response(repository.save(entry));
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse findAll(int page, int size) {
        return FilmEntryPageResponse.from(repository.findAll(page(page, size)).map(this::response));
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) { return response(get(id)); }

    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        checks.validate(request);
        var entry = get(id);
        apply(entry, request.title(), request.synopsis(), request.tags(), request.ownerId());
        return response(repository.save(entry));
    }

    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        checks.validate(request);
        var entry = get(id);
        apply(entry, request.title() == null ? entry.getTitle() : request.title(),
                request.synopsis() == null ? entry.getSynopsis() : request.synopsis(),
                request.tags() == null ? entry.getTags() : request.tags(),
                request.ownerId() == null ? entry.getOwner().getId() : request.ownerId());
        return response(repository.save(entry));
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse searchByTag(String tag, int page, int size) {
        FilmmakerProfileService.checkTag(tag);
        return FilmEntryPageResponse.from(repository.findDistinctByTag(tag.trim(), page(page, size)).map(this::response));
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse findByOwnerId(Long ownerId, int page, int size) {
        owner(ownerId);
        return FilmEntryPageResponse.from(repository.findByOwner_Id(ownerId, page(page, size)).map(this::response));
    }

    private FilmEntry get(Long id) {
        return repository.findById(id).orElseThrow(() -> new FilmEntryNotFoundException(id));
    }

    private FilmmakerProfile owner(Long id) {
        return profiles.findById(id).orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }

    private void apply(FilmEntry entry, String title, String synopsis, Collection<String> tags, Long ownerId) {
        var profile = owner(ownerId);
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
