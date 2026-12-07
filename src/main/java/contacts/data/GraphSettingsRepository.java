package contacts.data;

import contacts.domain.HiddenLink;
import contacts.domain.LinkRule;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Which rules are on and which links are hidden. A rule with no row is on. */
@Repository
public class GraphSettingsRepository {

    private final JdbcTemplate jdbc;

    public GraphSettingsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Set<LinkRule> enabledRules() {
        Set<LinkRule> enabled = EnumSet.allOf(LinkRule.class);
        jdbc.queryForList("SELECT rule FROM graph_rule_setting WHERE enabled = FALSE", String.class)
                .forEach(name -> enabled.remove(LinkRule.valueOf(name)));
        return enabled;
    }

    public void setEnabled(LinkRule rule, boolean enabled) {
        jdbc.update("DELETE FROM graph_rule_setting WHERE rule = ?", rule.name());
        jdbc.update("INSERT INTO graph_rule_setting (rule, enabled) VALUES (?, ?)", rule.name(), enabled);
    }

    public Set<HiddenLink> hidden() {
        return new HashSet<>(jdbc.query("SELECT contact_a, contact_b, rule FROM hidden_link",
                (rs, row) -> new HiddenLink(rs.getLong("contact_a"), rs.getLong("contact_b"),
                        LinkRule.valueOf(rs.getString("rule")))));
    }

    public void hide(HiddenLink link) {
        show(link);
        jdbc.update("INSERT INTO hidden_link (contact_a, contact_b, rule) VALUES (?, ?, ?)",
                link.firstId(), link.secondId(), link.rule().name());
    }

    public void show(HiddenLink link) {
        jdbc.update("DELETE FROM hidden_link WHERE contact_a = ? AND contact_b = ? AND rule = ?",
                link.firstId(), link.secondId(), link.rule().name());
    }
}
