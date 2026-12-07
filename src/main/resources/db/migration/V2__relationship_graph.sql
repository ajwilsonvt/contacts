-- The user's choices about the relationship graph. Links themselves are derived
-- from contacts on every request and are never stored.

CREATE TABLE graph_rule_setting (
    rule    VARCHAR(40) PRIMARY KEY,
    enabled BOOLEAN     NOT NULL
);

CREATE TABLE hidden_link (
    contact_a BIGINT      NOT NULL REFERENCES contact (id) ON DELETE CASCADE,
    contact_b BIGINT      NOT NULL REFERENCES contact (id) ON DELETE CASCADE,
    rule      VARCHAR(40) NOT NULL,
    PRIMARY KEY (contact_a, contact_b, rule),
    CHECK (contact_a < contact_b)
);
