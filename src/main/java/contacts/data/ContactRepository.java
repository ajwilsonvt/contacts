package contacts.data;

import contacts.domain.Contact;
import contacts.domain.ContactDraft;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/** SQL access to contacts and their tags. Every statement binds parameters. */
@Repository
public class ContactRepository {

    private static final String COLUMNS =
            "id, name, organization, phone, email, notes, created_at, updated_at";

    private final JdbcTemplate jdbc;

    public ContactRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Contact> findAll() {
        return withTags(jdbc.query("SELECT " + COLUMNS + " FROM contact ORDER BY LOWER(name), id", this::row));
    }

    /** Case-insensitive substring search over name, organization, email, phone and tags. */
    public List<Contact> search(String text) {
        String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
        String sql = "SELECT " + COLUMNS + " FROM contact c WHERE LOWER(c.name) LIKE ? ESCAPE '\\'"
                + " OR LOWER(c.organization) LIKE ? ESCAPE '\\' OR LOWER(c.email) LIKE ? ESCAPE '\\'"
                + " OR c.phone LIKE ? ESCAPE '\\'"
                + " OR EXISTS (SELECT 1 FROM contact_tag t WHERE t.contact_id = c.id AND t.tag LIKE ? ESCAPE '\\')"
                + " ORDER BY LOWER(c.name), c.id";
        return withTags(jdbc.query(sql, this::row, pattern, pattern, pattern, pattern, pattern));
    }

    public Contact findById(long id) {
        List<TagLess> found = jdbc.query("SELECT " + COLUMNS + " FROM contact WHERE id = ?", this::row, id);
        return found.isEmpty() ? null : withTags(found).get(0);
    }

    public long insert(ContactDraft draft) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO contact (name, organization, phone, email, notes) VALUES (?, ?, ?, ?, ?)",
                    new String[] {"id"});
            bindFields(statement, draft);
            return statement;
        }, keys);
        long id = keys.getKey().longValue();
        replaceTags(id, draft.getTags());
        return id;
    }

    /** Returns false if no contact has the id. */
    public boolean update(long id, ContactDraft draft) {
        int updated = jdbc.update(
                "UPDATE contact SET name = ?, organization = ?, phone = ?, email = ?, notes = ?,"
                        + " updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                draft.getName(), draft.getOrganization(), draft.getPhone(), draft.getEmail(), draft.getNotes(), id);
        if (updated == 0) {
            return false;
        }
        replaceTags(id, draft.getTags());
        return true;
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM contact WHERE id = ?", id) > 0;
    }

    private void replaceTags(long id, List<String> tags) {
        jdbc.update("DELETE FROM contact_tag WHERE contact_id = ?", id);
        for (String tag : tags) {
            jdbc.update("INSERT INTO contact_tag (contact_id, tag) VALUES (?, ?)", id, tag);
        }
    }

    private List<Contact> withTags(List<TagLess> rows) {
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, List<String>> tags = new HashMap<>();
        jdbc.query("SELECT contact_id, tag FROM contact_tag ORDER BY tag", (ResultSet rs) -> {
            tags.computeIfAbsent(rs.getLong("contact_id"), key -> new ArrayList<>()).add(rs.getString("tag"));
        });
        List<Contact> contacts = new ArrayList<>(rows.size());
        for (TagLess row : rows) {
            contacts.add(row.with(tags.getOrDefault(row.id, Collections.<String>emptyList())));
        }
        return contacts;
    }

    private TagLess row(ResultSet rs, int rowNumber) throws SQLException {
        return new TagLess(rs.getLong("id"), rs.getString("name"), rs.getString("organization"),
                rs.getString("phone"), rs.getString("email"), rs.getString("notes"),
                rs.getTimestamp("created_at"), rs.getTimestamp("updated_at"));
    }

    private static void bindFields(PreparedStatement statement, ContactDraft draft) throws SQLException {
        statement.setString(1, draft.getName());
        statement.setString(2, draft.getOrganization());
        statement.setString(3, draft.getPhone());
        statement.setString(4, draft.getEmail());
        statement.setString(5, draft.getNotes());
    }

    static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** A contact row before its tags are attached. */
    private static final class TagLess {
        final long id;
        final String name;
        final String organization;
        final String phone;
        final String email;
        final String notes;
        final Timestamp createdAt;
        final Timestamp updatedAt;

        TagLess(long id, String name, String organization, String phone, String email, String notes,
                Timestamp createdAt, Timestamp updatedAt) {
            this.id = id;
            this.name = name;
            this.organization = organization;
            this.phone = phone;
            this.email = email;
            this.notes = notes;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        Contact with(List<String> tags) {
            return new Contact(id, name, organization, phone, email, notes, tags,
                    createdAt.toInstant(), updatedAt.toInstant());
        }
    }
}
