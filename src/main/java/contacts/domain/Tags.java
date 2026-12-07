package contacts.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Tags are short lowercase labels such as "work" or "book-club". */
public final class Tags {

    public static final int MAX_TAGS = 10;
    public static final int MAX_LENGTH = 30;
    private static final Pattern VALID = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

    private Tags() {
    }

    /** Lowercases, trims, de-duplicates, sorts and validates a tag list. */
    public static List<String> normalize(List<String> raw) {
        TreeSet<String> tags = new TreeSet<>();
        if (raw != null) {
            for (String tag : raw) {
                if (tag == null) {
                    continue;
                }
                String clean = tag.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
                if (clean.isEmpty()) {
                    continue;
                }
                if (clean.length() > MAX_LENGTH || !VALID.matcher(clean).matches()) {
                    throw new InvalidFieldException("tags",
                            "\"" + tag + "\" is not a valid tag: use letters, digits and dashes, up to "
                                    + MAX_LENGTH + " characters");
                }
                tags.add(clean);
            }
        }
        if (tags.size() > MAX_TAGS) {
            throw new InvalidFieldException("tags", "at most " + MAX_TAGS + " tags per contact");
        }
        return new ArrayList<>(tags);
    }
}
