# Peer Tutoring Exchange

Lab 02 Spring Boot project for tutor profiles and tutoring offers.

## Requirements

- Java 17
- Maven Wrapper included in the project

## Setup

```powershell
cd "C:\Users\tarug\Peer Tutoring Exchange\peertutoringexchange"
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`.

## Database

The project uses H2 file storage:

```text
jdbc:h2:file:./data/peer-tutoring-exchange
```

Data is saved in the `data` directory and survives application restarts. Hibernate updates the schema automatically. The H2 settings are in `src/main/resources/application.properties`.

## DTO decisions

- Separate Create, Replace, Patch, and Response DTOs are used for both resources.
- `PATCH` uses nullable fields. A supplied field is changed; an omitted field or an explicit JSON `null` is left unchanged. A blank or empty supplied string returns 400.
- `PUT` replaces the full editable state and requires all fields.
- Search matches one complete tag, case-insensitively. Tag search and owner listing contain no global pagination.

## Endpoints

### Tutor profiles

| Method | Path | Status |
|---|---|---|
| POST | `/api/profiles` | 201 |
| GET | `/api/profiles` | 200 |
| GET | `/api/profiles/{id}` | 200 |
| PUT | `/api/profiles/{id}` | 200 |
| PATCH | `/api/profiles/{id}` | 200 |
| GET | `/api/profiles/search?tag=java` | 200 |

Create example:

```json
{
  "tutorName": "Asha Rao",
  "contactEmail": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "subjectTags": "java"
}
```

### Tutoring offers

| Method | Path | Status |
|---|---|---|
| POST | `/api/listings` | 201 |
| GET | `/api/listings` | 200 |
| GET | `/api/listings/{id}` | 200 |
| PUT | `/api/listings/{id}` | 200 |
| PATCH | `/api/listings/{id}` | 200 |
| GET | `/api/listings/search?tag=collections` | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | 200 |

Create example:

```json
{
  "offerTitle": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "topicTags": "collections",
  "tutorId": 1
}
```

## Verification checklist

- Create Asha Rao and confirm 201.
- Create the Java collections listing under tutor id 1 and confirm 201.
- Search profiles with `tag=JAVA` and listings with `tag=COLLECTIONS`.
- GET a profile and listing and confirm DTO fields are returned.
- PUT and PATCH both resources.
- PATCH one field and confirm the remaining fields are unchanged.
- Explicit `null` in a PATCH preserves the existing field.
- Search with no matches returns `[]`.
- GET `/api/profiles/999` returns 404.
- GET `/api/listings/by-owner/999` returns 404.
- Create a second profile with `asha@example.test` and confirm 409.
- Restart the application and confirm existing records remain in the H2 file database.

## Tests

```powershell
.\mvnw.cmd test
```
