# Film Festival Submission Portal

This Spring Boot project keeps track of filmmakers and their film listings. Each listing belongs to a filmmaker.

## Run the project

You need Java 17 and Maven 3.

Open a terminal in the project folder and run

```sh
mvn spring-boot:run
```

The API runs on `http://localhost:8080`. It uses an H2 database and saves its data in the `data` folder.

To run the tests, open another terminal in the project folder and run

```sh
mvn test
```

## Try it out

Create a filmmaker with `POST /api/profiles` using this JSON body.

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Use the ID returned by the API as the owner ID when creating a listing with `POST /api/listings`.

```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

Change `ownerId` if your profile has a different ID.

## Lab 03 routes

| Method | Path | What it does |
| --- | --- | --- |
| GET | /api/profiles | List profiles |
| GET | /api/profiles/search?tag=documentary | Find profiles by tag |
| GET | /api/listings | List films |
| GET | /api/listings/search?tag=short-film | Find films by tag |
| GET | /api/listings/by-owner/1 | List films for one filmmaker |

These routes accept `page` and `size`. For example, open `http://localhost:8080/api/listings?page=0&size=2`. Page numbers start at 0. The default size is 10 and the maximum is 100.

Both resources also support GET, PUT and PATCH on their individual IDs. PUT replaces the editable fields. PATCH changes the fields you send. Send `{"tags":[]}` to clear tags.

## Validation and errors

Names and titles must be 2 to 100 characters. Bio and synopsis must be 5 to 1000 characters. Each resource can have up to 10 tags, with 1 to 40 characters per tag after trimming. Email must be valid and unique.

Invalid requests return 400, missing records return 404 and duplicate emails return 409. Error responses include the status, message, path and any field errors.

More request examples are in [requests/portal.http](requests/portal.http). The tests cover the main API workflow, pagination, errors and database persistence after restart.
