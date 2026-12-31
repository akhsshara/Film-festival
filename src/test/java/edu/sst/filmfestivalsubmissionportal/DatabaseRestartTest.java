package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseRestartTest {
    @TempDir
    Path directory;

    @Test
    void recordsSurviveRestart() {
        String url = "jdbc:h2:file:" + directory.resolve("festival").toAbsolutePath();
        Long listingId;
        Long profileId;
        try (var app = start(url)) {
            var profile = app.getBean(FilmmakerProfileService.class).create(
                    new FilmmakerProfileCreateRequest("Mira Sen", "mira@example.test",
                            "Independent documentary filmmaker", List.of("documentary")));
            profileId = profile.id();
            listingId = app.getBean(FilmEntryService.class).create(
                    new FilmEntryCreateRequest("Night Market",
                            "Short documentary about an evening market",
                            List.of("short-film"), profileId)).id();
        }
        try (var app = start(url)) {
            var listing = app.getBean(FilmEntryService.class).findById(listingId);
            assertEquals("Night Market", listing.title());
            assertEquals(profileId, listing.ownerId());
            assertEquals("Mira Sen", app.getBean(FilmmakerProfileService.class)
                    .findById(profileId).name());
        }
    }

    private org.springframework.context.ConfigurableApplicationContext start(String url) {
        return new SpringApplicationBuilder(FilmFestivalSubmissionPortalApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=" + url);
    }
}
