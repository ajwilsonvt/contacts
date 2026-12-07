# How Contact Organizer works

Contact Organizer is a Spring Boot REST API with an AngularJS single-page client. Its core is ordinary CRUD over contacts. Its distinctive feature is **explainable duplicate detection**: the app notices that "Bob Alvarez" and "Robert Alvarez" with the same phone number are probably one person, says why, and lets you resolve it. This document walks through the architecture, the matching algorithm, and the decisions that keep the API predictable.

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

A single `@RestControllerAdvice` maps **every** failure to the same JSON:

```json
{"status":400,"error":"validation_failed","message":"Some fields are invalid.",
 "fieldErrors":[{"field":"email","message":"must be a valid email address"}]}
```

| Failure | Status | `error` |
|---|---|---|
| invalid fields or tags | 400 | `validation_failed` |
| unparseable JSON, non-numeric id | 400 | `malformed_request` |
| wrong content type | 415 | `unsupported_media_type` |
| unknown id | 404 | `not_found` |
| anything unexpected | 500 | `internal_error`; details are logged, never returned |

The client relies on that contract: `fieldErrors` attach to their form fields, and every other error appears in one alert.

## 7. The AngularJS client

The client is plain AngularJS 1.5 with `ngRoute`, `controllerAs` syntax, and explicit dependency annotations (`ng-strict-di`), so it survives minification. A single `ContactsApi` factory wraps `$http`. It resolves with data and rejects with the server's `ApiError`, or with a friendly message if the server is unreachable.

Every view has explicit **loading, empty, error, and ready** states, driven by `ng-switch`, with `aria-live` so screen readers hear changes. Search is debounced by 250 ms. AngularJS's `{{ }}` interpolation escapes all contact data, and no view uses `ng-bind-html`.

Because the API and client share an origin, the wildcard CORS policy from the prototype (`allowCredentials` with origin `*`) was removed entirely rather than tightened.

## 8. How it's tested

- **Domain unit tests (JUnit 4)** cover the normalization tables (accents, word order, nicknames, apostrophes, phone prefixes) and the detector: signal lists, threshold edge cases, dismissal filtering, noisy-OR arithmetic, self-pairing.
- **API tests** use `@SpringBootTest` with MockMvc against the real Spring MVC stack and the migrated, seeded H2 database. They cover sorting, search including a literal `%`, full create/read/update/delete, field-ordered validation errors, malformed JSON, type mismatches, unsupported media types, unknown ids, suggestion content, idempotent dismissal, and transactional merge. Each test runs in a transaction that is rolled back, so tests can't affect each other.
