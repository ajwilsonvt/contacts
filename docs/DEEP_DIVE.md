# How Contact Organizer works

Contact Organizer is a Spring Boot REST API with a small browser client. Its core is ordinary CRUD over contacts. Its distinctive feature is **explainable duplicate detection**: the app notices that "Bob Alvarez" and "Robert Alvarez" with the same phone number are probably one person, says why, and lets you resolve it. This document walks through the architecture, the matching algorithm, and the decisions that keep the API predictable.

## 1. Layers and what each may know

```
api/       controllers, request DTOs, one error format        (HTTP in, JSON out)
service/   use cases and transactions                         (orchestration)
data/      JdbcTemplate repositories                          (SQL only)
domain/    normalization, scoring, the Contact model          (pure Java, no Spring)
```

- **Controllers stay thin.** They validate a DTO, call one service method, and return the result. No SQL or business rules appear there.
- **The domain package is plain Java.** It imports nothing from Spring, so it compiles and runs without a container, and its tests take milliseconds.
- **Repositories bind every value as a parameter.** The original prototype's lookup, "insert, then select the id by name", returned the wrong row whenever two contacts shared a name, which is the exact situation this app exists to handle. Inserts now ask the driver for the generated key (`KeyHolder`). That works on both H2 and PostgreSQL.

## 2. A database that needs no installation

The default profile runs **H2 in memory, in PostgreSQL compatibility mode**. Flyway runs two locations on startup:

- `db/migration`: the real schema, shared by every environment
- `db/demo`: fictional seed contacts, loaded only by the default profile

The `postgres` profile uses only `db/migration`, and reads its URL, user and password from environment variables **with no defaults**. Spring stops at startup with a named "could not resolve placeholder" error if one is missing. No credentials are tracked.

Both profiles use the same repositories, the same SQL, and the same migrations. Demo mode is a different *datasource*, not a different code path. The schema sticks to the overlap of the two dialects (`BIGSERIAL`, `VARCHAR`, `TIMESTAMP DEFAULT CURRENT_TIMESTAMP`), so the API tests run against H2 with the same migrations that will build a production database.

## 3. Normalization: making different spellings comparable

Duplicate detection starts by reducing each field to a **comparison key**:

| Field | Normalization | Example |
|---|---|---|
| Name | Unicode NFKD decomposition, combining marks removed, lowercased, punctuation to spaces, nicknames mapped to formal names, tokens sorted | `García, José` → `garcia jose` · `Bob Alvarez` → `alvarez robert` |
| Phone | digits only; a leading `1` dropped from 11-digit numbers (North American calling code) | `+1 (555) 010-0101` → `5550100101` |
| Email | trimmed and lowercased | `JOSE.Garcia@Example.test` → `jose.garcia@example.test` |
| Organization | same folding as names, without sorting | `Northwind Labs` ≈ `northwind labs` |

Two details matter:

- **NFKD plus mark removal.** `é` can be stored as one code point or as `e` plus a combining accent. Decomposing first makes both forms identical. Removing `\p{M}` then strips the accents, so `José` matches `Jose`.
- **Minimum phone length.** Fragments shorter than 7 digits produce an empty key and never count as a match. Otherwise two contacts with extension "0101" would look identical.

## 4. Scoring: independent evidence, combined honestly

Comparing two contacts produces a list of **signals**, each with a fixed weight:

| Signal | Weight | Fires when |
|---|---|---|
| Identical names | 0.60 | names equal, ignoring case |
| Equivalent names | 0.55 | name keys equal (accents, order, nicknames) |
| Similar names | 0.40 | name keys differ by ≤ 1 edit (≤ 2 for long names) |
| Same email | 0.60 | email keys equal |
| Same phone | 0.50 | phone keys equal |
| Same organization | 0.20 | organization keys equal |

Only the strongest name signal is recorded, so one name can't count twice. Weights combine as a **noisy-OR**:

```
score = 1 − (1 − w₁)(1 − w₂)…
```

Each signal is treated as an independent chance of catching a real duplicate. Agreeing evidence raises confidence with diminishing returns, and the score can never exceed 1. Pairs scoring at least 0.5 are suggested. The threshold is designed so that:

- a shared organization alone (0.20) never suggests a duplicate, because colleagues are not duplicates
- a one-letter name difference alone (0.40) does not either
- that same typo **plus** a shared organization (0.52) does, which catches *Katherine/Katharine Moore at Lakeside School*

Every suggestion carries its reasons and the concrete values behind them, e.g. `Same phone number (+1 555-010-0101 ≈ (555) 010-0101)`. The client shows each reason with its weight, so the score is never a black box.

## 5. Resolution is always a human decision

The API never merges anything on its own:

- **Keep both** (`POST /api/duplicates/dismiss`) records the pair in `duplicate_dismissal`. The pair is stored smallest id first, with a `CHECK (contact_a < contact_b)` constraint, so (5, 6) and (6, 5) are the same row. Dismissing twice is a no-op. The pair is never suggested again, and both contacts stay untouched.
- **Merge** opens a field-by-field chooser in the client. The user picks which contact's value wins for each field, and tags are combined. `POST /api/duplicates/merge` then updates the kept contact and deletes the other **in one transaction**. Either both happen or neither does.

## 6. One error format, enforced at the boundary

Request DTOs carry Bean Validation annotations: `@NotBlank`, `@Size`, `@Email`, and a `@Pattern` that allows only phone characters. Tag rules are more involved (lowercase, dashes, at most 10), so they live in the domain's `Tags.normalize` and raise `InvalidFieldException`.

A single `@RestControllerAdvice` maps **every** failure to RFC 9457 problem details, sent as `application/problem+json`:

```json
{"status":400,"title":"Bad Request","detail":"Some fields are invalid.","code":"validation_failed",
 "fieldErrors":[{"field":"email","message":"must be a valid email address"}]}
```

| Failure | Status | `code` |
|---|---|---|
| invalid fields or tags | 400 | `validation_failed` |
| unparseable JSON, bad or missing parameter | 400 | `malformed_request` |
| wrong content type | 415 | `unsupported_media_type` |
| unknown id or address | 404 | `not_found` |
| anything unexpected | 500 | `internal_error`; details are logged, never returned |

## 7. A client with no build step

AngularJS reached end of life in 2021. The client is now a few ES modules that Spring serves as they are, so `make dev` stays the only command. A hash router calls one function per view. Elements are built with text nodes only, so contact data is never parsed as HTML. A `Content-Security-Policy` allows this origin and nothing else, and the server listens on the local machine only, because there are no accounts.

## 8. The relationship graph

Links are **derived on every request**, never stored. `LinkRule` is a registry: each rule reduces a contact to keys, and contacts sharing a key are linked with that key as the reason.

| Rule | Key |
|---|---|
| Same organization | folded organization name |
| Shared tag | each tag |
| Same email domain | domain, skipping common public mail providers |
| Same phone number | normalized digits |

A group larger than 25 draws nothing: it says little about any pair and would produce hundreds of lines. Only the user's choices are stored (disabled rules and hidden links), so editing a contact can never leave a stale link behind. In the demo, work addresses share their organization's domain, so the email rule mostly confirms the organization rule; turning either off shows how much one broad rule contributes.

The layout runs in Java and has three deterministic steps. First, contacts are split into connected groups, and each group gets its own cell of a grid, largest first. Running one simulation over everything would let unrelated groups push each other into the corners. Second, a small Fruchterman-Reingold simulation places each group: it starts on a circle in id order and runs a fixed number of steps with no randomness. A pair with several reasons pulls only once. Third, a relaxation pass nudges nodes apart until no two names overlap. The same data always draws the same picture. The browser renders it as SVG. On a narrow screen the diagram scrolls sideways instead of shrinking the names. Because a diagram is useless to a screen reader, the same connections are listed underneath as "connected through …" with the controls to hide them.

## 9. Upgrading existing data

The earlier release's Flyway kept its history in a table that current Flyway does not read. The `postgres` profile therefore baselines a non-empty schema at version 1 and applies later migrations on top. `UpgradeTest` builds a version 1 database by hand, upgrades it and checks the row survived. The trade-off: pointing the profile at an unrelated non-empty schema would baseline it instead of failing, so give the app its own database.

## 10. How it's tested

- **Domain unit tests** cover normalization, duplicate scoring, link rules (enumerated from the registry), layout determinism and label spacing.
- **API tests** drive the real Spring MVC stack against the migrated, seeded H2 database, each in a rolled-back transaction.
- **The upgrade test** covers the version 1 path on H2. PostgreSQL itself and the browser client have no automated test.
