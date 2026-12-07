package contacts.api;

import java.util.Collections;
import java.util.List;

/**
 * The one error shape every endpoint returns:
 * {"status":400,"error":"validation_failed","message":"...","fieldErrors":[{"field":"email","message":"..."}]}
 */
public final class ApiError {

    /** A problem with one request field. */
    public static final class FieldError {
        private final String field;
        private final String message;

        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public String getField() {
            return field;
        }

        public String getMessage() {
            return message;
        }
    }

    private final int status;
    private final String error;
    private final String message;
    private final List<FieldError> fieldErrors;

    public ApiError(int status, String error, String message, List<FieldError> fieldErrors) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.fieldErrors = Collections.unmodifiableList(fieldErrors);
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public List<FieldError> getFieldErrors() {
        return fieldErrors;
    }
}
