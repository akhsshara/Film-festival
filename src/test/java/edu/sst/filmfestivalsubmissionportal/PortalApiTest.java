package edu.sst.filmfestivalsubmissionportal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:portaltest;DB_CLOSE_DELAY=-1")
class PortalApiTest {
    @LocalServerPort
    private int port;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void workflowValidationAndPages() throws Exception {
        String profile = """
                {"name":"Mira Sen","email":"mira@example.test",
                 "bio":"Independent documentary filmmaker","tags":["documentary"]}
                """;
        long owner = call("POST", "/api/profiles", profile, 201).path("id").asLong();
        call("POST", "/api/profiles", profile.replace("mira@", "MIRA@"), 409);
        call("POST", "/api/profiles", "{\"name\":\"X\",\"email\":\"bad\",\"bio\":\"x\",\"tags\":[]}", 400);
        call("PUT", "/api/profiles/" + owner, "{\"name\":\"Mira Sen\"}", 400);
        call("PATCH", "/api/profiles/" + owner, "{\"bio\":null}", 400);
        call("PATCH", "/api/profiles/" + owner, "{\"name\":\"  x  \"}", 400);
        call("PATCH", "/api/profiles/" + owner, "{\"tags\":[\"\"]}", 400);
        call("PATCH", "/api/profiles/" + owner, "{}", 200);
        call("PUT", "/api/profiles/" + owner, profile, 200);
        var updated = call("PATCH", "/api/profiles/" + owner, "{\"bio\":\"Updated biography\"}", 200);
        assertEquals("Mira Sen", updated.path("name").asString());
        call("POST", "/api/profiles", profile.replace("Mira Sen", "Riya Shah").replace("mira@", "riya@"), 201);
        call("POST", "/api/profiles", profile.replace("Mira Sen", "Arun Rao").replace("mira@", "arun@"), 201);

        String listing = """
                {"title":"Night Market","synopsis":"Short documentary about an evening market",
                 "tags":["short-film"],"ownerId":%d}
                """.formatted(owner);
        long listingId = call("POST", "/api/listings", listing, 201).path("id").asLong();
        call("POST", "/api/listings", listing.replace("Night Market", "Morning Market"), 201);
        call("POST", "/api/listings", listing.replace("Night Market", "Street Stories"), 201);
        call("POST", "/api/listings", "{\"title\":\"X\",\"synopsis\":\"x\",\"tags\":[],\"ownerId\":0}", 400);
        call("PUT", "/api/listings/" + listingId, "{\"title\":\"New title\"}", 400);
        call("PATCH", "/api/listings/" + listingId, "{\"title\":null}", 400);
        call("PATCH", "/api/listings/" + listingId, "{\"ownerId\":0}", 400);
        call("PATCH", "/api/listings/" + listingId, "{\"tags\":[null]}", 400);
        call("PUT", "/api/listings/" + listingId, listing, 200);
        var cleared = call("PATCH", "/api/listings/" + listingId, "{\"tags\":[]}", 200);
        assertEquals(0, cleared.path("tags").size());
        assertEquals("Night Market", cleared.path("title").asString());
        call("PATCH", "/api/listings/" + listingId, "{\"tags\":[\"short-film\"]}", 200);
        call("PATCH", "/api/listings/" + listingId, "{}", 200);

        checkPage("/api/profiles?page=0&size=2", 2, 3, 2);
        checkPage("/api/profiles/search?tag=DoCuMeNtArY&page=1&size=2", 1, 3, 2);
        checkPage("/api/listings?page=0&size=2", 2, 3, 2);
        checkPage("/api/listings/search?tag=SHORT-FILM&page=1&size=2", 1, 3, 2);
        checkPage("/api/listings/by-owner/" + owner + "?page=0&size=2", 2, 3, 2);
        var first = call("GET", "/api/listings?size=2", null, 200);
        assertEquals(listingId, first.path("content").get(0).path("id").asLong());
        var empty = call("GET", "/api/listings/search?tag=animation", null, 200);
        assertEquals(0, empty.path("totalPages").asInt());
        assertTrue(empty.path("first").asBoolean());
        assertTrue(empty.path("last").asBoolean());
        var beyond = call("GET", "/api/listings?page=99&size=2", null, 200);
        assertEquals(0, beyond.path("content").size());
        assertEquals(3, beyond.path("totalElements").asLong());

        for (String path : new String[]{"/api/profiles?page=-1", "/api/listings?size=0",
                "/api/profiles/search?tag=documentary&size=101", "/api/listings/by-owner/0",
                "/api/listings/0", "/api/profiles/nope", "/api/listings?page=abc",
                "/api/profiles/search", "/api/listings/search?tag=",
                "/api/profiles/search?tag=" + "a".repeat(41)}) {
            var error = call("GET", path, null, 400);
            assertEquals(400, error.path("status").asInt());
            assertTrue(error.has("errors"));
        }
        call("GET", "/api/listings/by-owner/999999", null, 404);
        call("GET", "/api/listings/999999", null, 404);
        call("GET", "/api/profiles/999999", null, 404);
        call("POST", "/api/listings", listing.replace("\"ownerId\":" + owner, "\"ownerId\":999999"), 404);
        call("POST", "/api/profiles", "{broken", 400);
        call("PUT", "/api/profiles", "{}", 405);
        var unchanged = call("GET", "/api/listings/" + listingId, null, 200);
        assertEquals("Night Market", unchanged.path("title").asString());
    }

    private void checkPage(String path, int count, long total, int pages) throws Exception {
        var result = call("GET", path, null, 200);
        assertEquals(count, result.path("content").size());
        assertEquals(total, result.path("totalElements").asLong());
        assertEquals(pages, result.path("totalPages").asInt());
        assertEquals(2, result.path("size").asInt());
    }

    private JsonNode call(String method, String path, String body, int expected) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(15));
        if (body == null) request.method(method, HttpRequest.BodyPublishers.noBody());
        else request.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
        var response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), method + " " + path + " " + response.body());
        return json.readTree(response.body());
    }
}
