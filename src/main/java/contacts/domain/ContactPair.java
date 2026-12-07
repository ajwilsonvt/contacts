package contacts.domain;

/** An unordered pair of contact ids, stored with the smaller id first. */
public final class ContactPair {

    private final long first;
    private final long second;

    private ContactPair(long first, long second) {
        this.first = first;
        this.second = second;
    }

    public static ContactPair of(long a, long b) {
        if (a == b) {
            throw new InvalidFieldException("ids", "a contact cannot be paired with itself");
        }
        return a < b ? new ContactPair(a, b) : new ContactPair(b, a);
    }

    public long getFirst() {
        return first;
    }

    public long getSecond() {
        return second;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ContactPair
                && ((ContactPair) other).first == first
                && ((ContactPair) other).second == second;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(first) * 31 + Long.hashCode(second);
    }
}
