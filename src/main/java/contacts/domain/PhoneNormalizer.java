package contacts.domain;

/**
 * Reduces a phone number to digits for comparison. Numbers are assumed to use
 * the North American calling code 1, so "+1 (555) 010-0101" and "555.010.0101"
 * compare equal; other international numbers compare on all their digits.
 */
public final class PhoneNormalizer {

    /** Shorter digit strings are too ambiguous to treat as a match. */
    public static final int MIN_COMPARABLE_DIGITS = 7;

    private PhoneNormalizer() {
    }

    /** Returns the comparison digits, or "" if there are too few to compare. */
    public static String key(String phone) {
        if (phone == null) {
            return "";
        }
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() == 11 && digits.charAt(0) == '1') {
            digits = digits.substring(1);
        }
        return digits.length() >= MIN_COMPARABLE_DIGITS ? digits : "";
    }
}
