-- Contacts, their tags, and duplicate pairs the user decided to keep apart.
-- Portable between PostgreSQL and H2 in PostgreSQL mode.

CREATE TABLE contact (
    id           BIGSERIAL     PRIMARY KEY,
    name         VARCHAR(100)  NOT NULL,
    organization VARCHAR(100),
    phone        VARCHAR(40),
    email        VARCHAR(254),
    notes        VARCHAR(2000),
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX ix_contact_name ON contact (name);

CREATE TABLE contact_tag (
    contact_id BIGINT      NOT NULL REFERENCES contact (id) ON DELETE CASCADE,
    tag        VARCHAR(30) NOT NULL,
    PRIMARY KEY (contact_id, tag)
);

CREATE TABLE duplicate_dismissal (
    contact_a    BIGINT    NOT NULL REFERENCES contact (id) ON DELETE CASCADE,
    contact_b    BIGINT    NOT NULL REFERENCES contact (id) ON DELETE CASCADE,
    dismissed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (contact_a, contact_b),
    CHECK (contact_a < contact_b)
);
