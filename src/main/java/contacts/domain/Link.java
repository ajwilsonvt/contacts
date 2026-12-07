package contacts.domain;

/** One reason two contacts are connected. The first id is always the smaller. */
public record Link(long firstId, long secondId, LinkRule rule, String detail) {
}
