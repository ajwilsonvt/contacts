package contacts.domain;

import java.util.Collections;
import java.util.List;

/** Validated, normalized field values for creating or updating a contact. */
public final class ContactDraft {

    private final String name;
    private final String organization;
    private final String phone;
    private final String email;
    private final String notes;
    private final List<String> tags;

    public ContactDraft(String name, String organization, String phone, String email, String notes,
                        List<String> tags) {
        this.name = name;
        this.organization = organization;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.tags = Collections.unmodifiableList(tags);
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
}
