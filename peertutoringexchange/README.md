# Peer Tutoring Exchange

Spring Boot Lab 03 project for tutor profiles and tutoring offers.

## Run

Requirements: Java 17.

```powershell
.\mvnw.cmd spring-boot:run
```

The application uses a persistent H2 database at `./data/peer-tutoring-exchange`. Hibernate updates the schema automatically.

## Request rules

- Profile names and offer titles: 2-100 nonblank characters after trimming.
- Email: valid format, at most 254 characters.
- Profile bio and offer description: 5-1000 nonblank characters after trimming.
- `subjectTags` and `topicTags`: required arrays with 0-10 nonblank tags, each 1-40 characters after trimming.
- Offer `tutorId`: positive ID of an existing profile.
- PATCH only changes supplied fields. Explicit `null` for a supplied editable field is invalid; `[]` clears tags; `{}` changes nothing.
- `page` defaults to 0; `size` defaults to 10 and must be 1-100. Results are ordered by generated ID ascending.

## Endpoints

### Profiles

| Method | Path |
|---|---|
| POST | `/api/profiles` |
| GET | `/api/profiles?page=0&size=10` |
| GET | `/api/profiles/{id}` |
| PUT | `/api/profiles/{id}` |
| PATCH | `/api/profiles/{id}` |
| GET | `/api/profiles/search?tag=java&page=0&size=10` |

Profile create example:

```json
{
  "tutorName": "Asha Rao",
  "contactEmail": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "subjectTags": ["java"]
}
```

### Listings

| Method | Path |
|---|---|
| POST | `/api/listings` |
| GET | `/api/listings?page=0&size=10` |
| GET | `/api/listings/{id}` |
| PUT | `/api/listings/{id}` |
| PATCH | `/api/listings/{id}` |
| GET | `/api/listings/search?tag=collections&page=0&size=10` |
| GET | `/api/listings/by-owner/{ownerId}?page=0&size=10` |

Listing create example:

```json
{
  "offerTitle": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "topicTags": ["collections"],
  "tutorId": 1
}
```

Collection responses include `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`. Single-record responses retain the Lab 02 response fields.

## Error response

Errors return JSON with `status`, `message`, `path`, and `errors`. Validation errors include field or parameter messages. The unexpected-error response uses the safe message `Internal server error`.

## Verify

```powershell
.\mvnw.cmd test
```

