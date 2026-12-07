package contacts.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Keep one contact with the field values the user picked, and delete the other. */
public class MergeRequest {

    @NotNull(message = "is required")
    private Long keepId;

    @NotNull(message = "is required")
    private Long removeId;

    @NotNull(message = "is required")
    @Valid
    private ContactRequest contact;

    public Long getKeepId() {
        return keepId;
    }

    public void setKeepId(Long keepId) {
        this.keepId = keepId;
    }

    public Long getRemoveId() {
        return removeId;
    }

    public void setRemoveId(Long removeId) {
        this.removeId = removeId;
    }

    public ContactRequest getContact() {
        return contact;
    }

    public void setContact(ContactRequest contact) {
        this.contact = contact;
    }
}
