package contacts.domain;

import java.util.Locale;

/**
 * Compares email addresses case-insensitively. The local part is technically
 * case-sensitive, but no mainstream provider treats it that way, and treating
 * case variants as the same mailbox is the safer assumption for suggestions.
 */
public final class EmailNormalizer {

    private EmailNormalizer() {
    }

    public static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
