package contacts.api;

import contacts.domain.ContactDraft;
import contacts.domain.Tags;
import java.util.List;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.hibernate.validator.constraints.Email;
import org.hibernate.validator.constraints.NotBlank;

/** The JSON body for creating, updating, or merging a contact. */
public class ContactRequest {

    @NotBlank(message = "is required")
    @Size(max = 100, message = "must be at most 100 characters")
    private String name;

    @Size(max = 100, message = "must be at most 100 characters")
    private String organization;

    @Size(max = 40, message = "must be at most 40 characters")
    @Pattern(regexp = "[0-9+().\\-\\s]*", message = "may contain only digits, spaces and + ( ) . -")
    private String phone;

    @Size(max = 254, message = "must be at most 254 characters")
    @Email(message = "must be a valid email address")
    private String email;

    @Size(max = 2000, message = "must be at most 2000 characters")
    private String notes;

    private List<String> tags;

    /** Trims text, turns blanks into nulls, and normalizes tags. */
    public ContactDraft toDraft() {
        return new ContactDraft(name.trim(), blankToNull(organization), blankToNull(phone),
                blankToNull(email), blankToNull(notes), Tags.normalize(tags));
    }

    private static String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
