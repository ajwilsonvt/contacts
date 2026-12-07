package contacts.domain;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Reduces a person's name to a comparison key: accents and case removed,
 * punctuation dropped, common nicknames mapped to a formal name, and tokens
 * sorted so "Garcia, Jose" and "José García" produce the same key.
 */
public final class NameNormalizer {

    private NameNormalizer() {
    }

    public static String key(String name) {
        List<String> tokens = tokens(name);
        Collections.sort(tokens);
        return String.join(" ", tokens);
    }

    /** Folded tokens before sorting, with nicknames replaced. */
    public static List<String> tokens(String name) {
        List<String> tokens = new ArrayList<>();
        for (String token : fold(name).split(" ")) {
            if (!token.isEmpty()) {
                tokens.add(Nicknames.formal(token));
            }
        }
        return tokens;
    }

    /** Removes accents and case and turns punctuation into spaces. */
    public static String fold(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD);
        String withoutMarks = decomposed.replaceAll("\\p{M}+", "");
        String apostrophesJoined = withoutMarks.replaceAll("['’]", "");
        return apostrophesJoined.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }
}
