# Contact Organizer

**Java 25 · Spring Boot 4.2 · JDBC · Flyway · H2/PostgreSQL · plain ES modules**

A contact organizer with a Spring REST API and a framework-free browser client served from the same origin. You can browse, search, add, edit and delete contacts. It also finds **likely duplicates** and explains each suggestion. You decide whether to keep both or merge field by field; nothing is merged silently. A **connections graph** shows who is linked to whom and why.

## Requirements

- JDK 25 (`sdk env` picks the pinned one). The Gradle wrapper fetches Gradle itself.
- A PostgreSQL install only for persistent storage. The default profile uses an in-memory H2 database seeded with demo contacts.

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
| GET | `/api/graph` | contacts, links with reasons, layout |
| PUT | `/api/graph/rules/{rule}` | turn a link rule on or off |
| POST / DELETE | `/api/graph/hidden` | hide or restore one link |
| GET | `/api/duplicates` | scored suggestions with reasons |
| POST | `/api/duplicates/dismiss` | keep both contacts |
| POST | `/api/duplicates/merge` | keep one with the chosen field values, delete the other |

Errors are `application/problem+json` with a stable `code` and a `fieldErrors` list.

[How it works](docs/DEEP_DIVE.md)
