# Film Festival Submission Portal

Lab 03 extends the Lab 02 Spring Boot API for filmmaker profiles and film listings. A profile can own multiple listings. Every listing belongs to an existing profile.

## Run locally

Install Java 17 and Maven 3, then run from the project folder.

```sh
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. H2 stores data in `data/film-festival`. Records remain after restarting. The database directory is ignored by Git.

Run the tests with

```sh
mvn test
```

## Routes

| Method | Path | Purpose |
| --- | --- | --- |
| POST | /api/profiles | Create profile |
| GET | /api/profiles | Page of profiles |
| GET | /api/profiles/{id} | Read profile |
| PUT | /api/profiles/{id} | Replace profile |
| PATCH | /api/profiles/{id} | Update supplied profile fields |
| GET | /api/profiles/search?tag=documentary | Search profiles by tag |
| POST | /api/listings | Create listing |
| GET | /api/listings | Page of listings |
| GET | /api/listings/{id} | Read listing |
| PUT | /api/listings/{id} | Replace listing |
| PATCH | /api/listings/{id} | Update supplied listing fields |
| GET | /api/listings/search?tag=short-film | Search listings by tag |
| GET | /api/listings/by-owner/{ownerId} | Page of an owner's listings |

## Try the API

Send JSON with `Content-Type: application/json`. Create a profile first with `POST /api/profiles`.

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Use the returned ID for `ownerId` in `POST /api/listings`. This example assumes the ID is 1.

```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

The [request checklist](requests/portal.http) includes both resources, pagination and error examples. Run requests individually and update the IDs to match your database.

## Validation and updates

- Names and titles must contain 2 to 100 characters after trimming.
- Email is required, must be valid and can contain at most 254 characters.
- Bio and synopsis must contain 5 to 1000 characters after trimming.
- Tags are a required array with 0 to 10 nonblank strings, each 1 to 40 characters after trimming. Tags are trimmed, lowercased and stored as a set.
- Listing owner IDs must be positive and refer to an existing profile.
- PUT requires the full editable state. PATCH validates supplied fields and leaves omitted fields unchanged. Explicit null is rejected for required fields. Send an empty array to clear tags. An empty PATCH object is a no-op.
- Tag search matches the complete tag without regard to case. The search tag must contain 1 to 40 characters after trimming.

## Pagination

All five collection routes accept `page` and `size`. Page defaults to 0 and size to 10. Size must be between 1 and 100. Results are sorted by ID ascending in the database.

For example, `GET /api/listings/search?tag=short-film&page=0&size=2` returns a page with this shape.

```json
{
  "content": [],
  "page": 0,
  "size": 2,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

An out-of-range page returns empty content and the matching totals. Searches with no matches return zero totals and both flags are true. A missing owner returns 404.

## Error responses

Errors have `status`, `message`, `path` and `errors`. Validation errors include field or parameter messages. Invalid requests return 400, missing records return 404 and duplicate emails return 409. Unexpected errors return 500 with a generic message. Framework errors retain their HTTP status.

## Verification

`PortalApiTest` covers the HTTP workflow, all five paginated routes, invalid requests, duplicate email, missing records and malformed JSON. `DatabaseRestartTest` checks file persistence across application restarts. `GlobalExceptionHandlerTest` checks the response for a simulated unexpected exception.

## Lab submission

Push the final commit and confirm the instructor can access the repository. Use `git rev-parse HEAD` to get the full pushed commit hash. The [Lab 03 submission form](https://forms.gle/1PNFhnn17jXfssFX7) asks for your full name, SST email, SST roll number, GitHub URL and commit hash.
