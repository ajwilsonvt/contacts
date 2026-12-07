package contacts.domain;

/** A link the user chose not to see. */
public record HiddenLink(long firstId, long secondId, LinkRule rule) {

    public static HiddenLink of(long a, long b, LinkRule rule) {
        ContactPair pair = ContactPair.of(a, b);
        return new HiddenLink(pair.getFirst(), pair.getSecond(), rule);
    }
}
