# Film Festival Submission Portal

Lab 02 is a Spring Boot REST API for filmmaker profiles and their film listings. A profile can own several listings. Each listing belongs to one existing profile.

## Run locally

Install Java 17 and Maven 3. From the project folder, run

```sh
mvn spring-boot:run
```

The API runs at `http://localhost:8080`. The application uses a file-based H2 database at `data/film-festival`. Hibernate creates or updates the tables on startup. The database files stay on disk after stopping the application. The data directory is ignored by Git.

To run the tests, use

```sh
mvn test
```

## API

| Method | Path | Controller method |
| --- | --- | --- |
| POST | /api/profiles | create |
| GET | /api/profiles | findAll |
| GET | /api/profiles/{id} | findById |
| PUT | /api/profiles/{id} | replace |
| PATCH | /api/profiles/{id} | patch |
| GET | /api/profiles/search?tag=documentary | searchByTag |
| POST | /api/listings | create |
| GET | /api/listings | findAll |
| GET | /api/listings/{id} | findById |
| PUT | /api/listings/{id} | replace |
| PATCH | /api/listings/{id} | patch |
| GET | /api/listings/search?tag=short-film | searchByTag |
| GET | /api/listings/by-owner/{ownerId} | findByOwnerId |

## Example requests

Create a profile with `POST /api/profiles` and content type `application/json`.

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Use the ID from the response as `ownerId` in `POST /api/listings`. The example below assumes the returned ID was 1.

```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

For `PATCH /api/listings/1`, send `{"title":"Market Lights"}` to change the title while keeping the other fields. The [request checklist](requests/portal.http) contains examples for both resources. Update the IDs to match your responses.

## DTO and update decisions

- Each resource has separate create, replace, patch and response DTOs. Responses include the generated ID. Listing responses also include the owner ID.
- Names, emails, titles and tags are required. Bio and synopsis may be null. Tags are stored as sets and trimmed and lowercased on write. Tag searches match a whole tag without regard to case.
- PUT replaces all editable fields. Omitting bio or synopsis sets it to null. PATCH changes only non-null fields. An explicit null in PATCH is ignored. Use PUT to clear a bio or synopsis.
- Email addresses are trimmed and lowercased. A duplicate email returns 409. Invalid requests return 400. Missing records and missing owners return 404. Create returns 201. Successful reads and updates return 200. Searches with no matches return an empty array.
- Listings reference profiles through a JPA many-to-one relationship. Tag searches use parameterized JPQL with distinct results.

## Verification

`PortalApiTest` exercises create, list, read, replace, patch, mixed-case tag search, empty search results, invalid input, duplicate email and owner lookup over HTTP. `DatabaseRestartTest` closes and reopens the application against the same file database and checks that the profile and listing remain available.

## Lab submission

Push the repository to GitHub and confirm the instructor can access it. Copy the full commit hash with `git rev-parse HEAD` after pushing. The [Lab 02 submission form](https://forms.gle/M1NUFd5hSbPWFdeH8) asks for your full name, SST email, SST roll number, repository URL and the full hash of the pushed commit.
