package contacts.data;

import contacts.domain.ContactPair;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Pairs of contacts the user has confirmed are different people. */
@Repository
public class DismissalRepository {

    private final JdbcTemplate jdbc;

    public DismissalRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Set<ContactPair> findAll() {
        List<ContactPair> pairs = jdbc.query("SELECT contact_a, contact_b FROM duplicate_dismissal",
                (rs, row) -> ContactPair.of(rs.getLong("contact_a"), rs.getLong("contact_b")));
        return new HashSet<>(pairs);
    }

    /** Idempotent: dismissing an already dismissed pair changes nothing. */
    public void add(ContactPair pair) {
        Integer existing = jdbc.queryForObject(
                "SELECT COUNT(*) FROM duplicate_dismissal WHERE contact_a = ? AND contact_b = ?",
                Integer.class, pair.getFirst(), pair.getSecond());
        if (existing == null || existing == 0) {
            jdbc.update("INSERT INTO duplicate_dismissal (contact_a, contact_b) VALUES (?, ?)",
                    pair.getFirst(), pair.getSecond());
        }
    }
}
