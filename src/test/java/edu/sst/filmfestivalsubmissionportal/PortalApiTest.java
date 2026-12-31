package edu.sst.filmfestivalsubmissionportal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:portaltest;DB_CLOSE_DELAY=-1")
class PortalApiTest {
    @LocalServerPort
    private int port;
    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void profileAndListingWorkflow() throws Exception {
        String profile = """
                {"name":"Mira Sen","email":"mira@example.test",
                 "bio":"Independent documentary filmmaker","tags":["documentary"]}
                """;
        var created = call("POST", "/api/profiles", profile, 201);
        long ownerId = id(created);
        call("POST", "/api/profiles", profile.replace("mira@", "MIRA@"), 409);
        assertTrue(call("GET", "/api/profiles", null, 200).contains("Mira Sen"));
        assertTrue(call("GET", "/api/profiles/" + ownerId, null, 200).contains("mira@example.test"));
        assertTrue(call("GET", "/api/profiles/search?tag=DoCuMeNtArY", null, 200).contains("Mira Sen"));
        assertEquals("[]", call("GET", "/api/profiles/search?tag=fiction", null, 200));
        call("POST", "/api/profiles", "{\"name\":\"\"}", 400);
        call("PUT", "/api/profiles/" + ownerId, profile, 200);
        String patched = call("PATCH", "/api/profiles/" + ownerId, "{\"bio\":\"Updated bio\"}", 200);
        assertTrue(patched.contains("Updated bio"));
        assertTrue(patched.contains("Mira Sen"));

        String listing = """
                {"title":"Night Market","synopsis":"Short documentary about an evening market",
                 "tags":["short-film"],"ownerId":%d}
                """.formatted(ownerId);
        long listingId = id(call("POST", "/api/listings", listing, 201));
        assertTrue(call("GET", "/api/listings", null, 200).contains("Night Market"));
        assertTrue(call("GET", "/api/listings/" + listingId, null, 200).contains("Night Market"));
        assertTrue(call("GET", "/api/listings/search?tag=SHORT-FILM", null, 200).contains("Night Market"));
        assertEquals("[]", call("GET", "/api/listings/search?tag=animation", null, 200));
        assertTrue(call("GET", "/api/listings/by-owner/" + ownerId, null, 200).contains("Night Market"));
        call("PUT", "/api/listings/" + listingId, listing, 200);
        String updated = call("PATCH", "/api/listings/" + listingId, "{\"title\":\"Market Lights\"}", 200);
        assertTrue(updated.contains("Market Lights"));
        assertTrue(updated.contains("short-film"));
        assertTrue(updated.contains("evening market"));
        call("POST", "/api/listings", listing.replace("\"ownerId\":" + ownerId, "\"ownerId\":999999"), 404);
        call("GET", "/api/listings/by-owner/999999", null, 404);
        call("GET", "/api/listings/999999", null, 404);
        call("PATCH", "/api/listings/" + listingId, "{\"title\":\"\"}", 400);
        call("GET", "/api/profiles/search?tag=", null, 400);
    }

    private long id(String json) {
        var matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(json);
        assertTrue(matcher.find(), json);
        return Long.parseLong(matcher.group(1));
    }

    private String call(String method, String path, String body, int expected) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        var response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), method + " " + path + " " + response.body());
        return response.body();
    }
}
