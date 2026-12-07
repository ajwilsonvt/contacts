# Contact Organizer

**Java 8 · Spring Boot 1.4 · JDBC · Flyway · H2/PostgreSQL · AngularJS 1.5 · Bootstrap 3**

A contact organizer with a Spring REST API and an AngularJS client served from the same origin. You can browse, search, add, edit and delete contacts. It also finds **likely duplicates** and explains each suggestion. You decide whether to keep both or merge field by field; nothing is merged silently.

## Requirements

- JDK 8 (for example via sdkman: `sdk install java 8.0.x-tem`). The Gradle wrapper fetches Gradle itself.
- PostgreSQL 9.4+ only for persistent storage. The default profile uses an in-memory H2 database seeded with demo contacts.

## Run

```sh
make dev          # ./gradlew bootRun on the demo profile, then opens http://localhost:8080
```

For persistent storage, copy `.env.example` to `.env`, set `SPRING_PROFILES_ACTIVE=postgres` and the `CONTACTS_DB_*` values, and point them at an empty database. Flyway creates the schema on startup.

## Test

```sh
make test         # domain unit tests plus MockMvc API tests against migrated H2
```

## API

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/contacts?q=` | list or search |
| GET / PUT / DELETE | `/api/contacts/{id}` | read, update, delete |
| POST | `/api/contacts` | create (`201` + `Location`) |
| GET | `/api/duplicates` | scored suggestions with reasons |
| POST | `/api/duplicates/dismiss` | keep both contacts |
| POST | `/api/duplicates/merge` | keep one with the chosen field values, delete the other |

Errors always use one shape: `{status, error, message, fieldErrors[]}`.

[How it works](docs/DEEP_DIVE.md)
