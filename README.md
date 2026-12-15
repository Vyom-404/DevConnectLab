# DevConnect

Spring Boot REST API for developer profiles and projects. Java 17, Spring Data JPA, PostgreSQL.

## Setup

1. Start PostgreSQL and create a database (the current local default is `devconnectlab`).
2. Update `src/main/resources/application.properties` for your PostgreSQL host, port, database, username, and password. Do not commit real credentials.
3. Run the app:

   ```bash
   ./mvnw spring-boot:run
   ```

The API listens on `http://localhost:8080`. Hibernate uses `ddl-auto=update` for this lab.

## Endpoints

| Method | Endpoint | Result |
|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer (`201`; duplicate email/phone returns `409`) |
| `GET` | `/api/v1/developers` | List developers (`200`, empty list when none) |
| `GET` | `/api/v1/developers/{id}` | Retrieve one developer (`404` if missing) |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill |
| `PUT` | `/api/v1/developers/{id}` | Replace all editable developer fields (`404` if missing; `409` for duplicate email/phone) |
| `PATCH` | `/api/v1/developers/{id}` | Update supplied developer fields only (`404` if missing; `409` for duplicate email/phone) |
| `POST` | `/api/v1/projects` | Create a project for an existing `developerId` (`201`; missing owner returns `404`) |
| `GET` | `/api/v1/projects` | List projects (`200`, empty list when none) |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve one project (`404` if missing) |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by skill |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned by that developer |
| `PUT` | `/api/v1/projects/{projectId}` | Replace all editable project fields (`404` if project or owner is missing) |
| `PATCH` | `/api/v1/projects/{projectId}` | Update supplied project fields only |

## DTO fields

- **Developer create/PUT request:** `name`, `email`, `phoneNumber`, `bio`, `city`, `githubUrl`, and `linkedInUrl` are strings; `yearsOfExperience` is a number; `skills` is a string array. `phoneNumber` must use `+<country code>-<number>` format (for example, `+91-9876543210`). PUT supplies the complete editable profile.
- **Developer PATCH request:** any subset of those fields. Omitted and explicit `null` values are unchanged; send `skills: []` to clear skills.
- **Developer response:** `id` is the generated ID; `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInUrl`, and `githubUrl` are strings; `skills` is an array of skill names; `yearsOfExperience` is numeric; `createdAt` and `updatedAt` are timestamps.
- **Project create/PUT request:** `projectTitle`, `projectDescription`, and `gitHubUrl` are strings; `skills` is a string array; `developerId` is the existing owner’s ID. PUT supplies the complete editable project.
- **Project PATCH request:** any subset. Omitted and explicit `null` values are unchanged; send `skills: []` to clear skills.
- **Project response:** `projectId` and `developerId` are IDs; `projectTitle`, `projectDescription`, and `gitHubUrl` are strings; `skills` is a string array; `projectCreatedAt` is a timestamp.

IDs and creation timestamps are server-controlled. Responses expose related data as skill names or a developer ID, not nested entity objects.

## Request checklist

Use these in Postman or another API client, in order; substitute the returned developer ID for `{developerId}` and project ID for `{projectId}`.

- [ ] `POST /api/v1/developers` with all required developer request fields; then `GET /api/v1/developers` and `GET /api/v1/developers/{id}`.
- [ ] `PUT /api/v1/developers/{id}` with the complete editable field set; `PATCH /api/v1/developers/{id}` with only `{"city":"Pune"}` and confirm other fields stay unchanged.
- [ ] Search a skill that exists and one that does not: `GET /api/v1/developers/search?skill=Java`.
- [ ] Repeat create/list/retrieve/PUT/PATCH for `/api/v1/projects`, setting `developerId` to the created developer ID.
- [ ] Check `GET /api/v1/projects/search?skill=Java` and `GET /api/v1/projects/developer/{developerId}`.
- [ ] Try an unknown ID (`404`) and duplicate developer email/phone (`409`). Restart the app and retrieve the created records to confirm database persistence.

## Checks and remaining work

Verified with `./mvnw -o -Dmaven.repo.local=/tmp/devconnect-m2 compile` and live requests against the configured PostgreSQL database. The checks covered developer and project create/list/retrieve/PUT/PATCH, preservation of omitted PATCH fields, matching and nonmatching skill searches, projects by developer, unknown IDs, missing project owner, duplicate developer email and phone conflicts, response DTO fields, and record persistence after restarting the app. Temporary verification records and their relationship rows were removed afterward. `mvn package` was not completed because the cached Maven repository lacks the Surefire plugin and network access was unavailable; the compile goal passed. The course group name above still needs to be filled in. No separate Postman collection is included; the checklist above is the API review guide.
