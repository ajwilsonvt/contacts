package contacts.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

/** A stored contact. Immutable; optional fields are null when absent. */
public final class Contact {

    private final long id;
    private final String name;
    private final String organization;
    private final String phone;
    private final String email;
    private final String notes;
    private final List<String> tags;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Contact(long id, String name, String organization, String phone, String email, String notes,
                   List<String> tags, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.organization = organization;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.tags = Collections.unmodifiableList(tags);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOrganization() {
        return organization;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getNotes() {
        return notes;
    }

    public List<String> getTags() {
        return tags;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
