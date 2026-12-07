package contacts.api;

import jakarta.validation.constraints.NotNull;

/** Mark two contacts as different people. */
public class DismissRequest {

    @NotNull(message = "is required")
    private Long firstId;

    @NotNull(message = "is required")
    private Long secondId;

    public Long getFirstId() {
        return firstId;
    }

    public void setFirstId(Long firstId) {
        this.firstId = firstId;
    }

    public Long getSecondId() {
        return secondId;
    }

    public void setSecondId(Long secondId) {
        this.secondId = secondId;
    }
}
