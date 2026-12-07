package contacts.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class GraphTest {

    private static Contact contact(long id, String org, String phone, String email, String... tags) {
        return new Contact(id, "Person " + id, org, phone, email, null, List.of(tags), Instant.EPOCH, Instant.EPOCH);
    }

    private static final Contact A =
            contact(1, "Northwind Labs", "(555) 010-0101", "a@northwind.test", "work");
    private static final Contact B =
            contact(2, "northwind labs", "+1 555 010 0101", "b@Northwind.test", "work");

    /** Enumerated from the registry, so a rule without a matching fixture fails here. */
    @ParameterizedTest
    @EnumSource(LinkRule.class)
    void everyRuleLinksWithAReasonAndCanBeDisabledOrHidden(LinkRule rule) {
        List<Link> links = GraphBuilder.links(List.of(B, A), EnumSet.of(rule), Set.of());
        assertEquals(1, links.size());
        assertEquals(1, links.get(0).firstId());
        assertTrue(!links.get(0).detail().isBlank());
        assertTrue(GraphBuilder.links(List.of(A, B), EnumSet.complementOf(EnumSet.of(rule)), Set.of())
                .stream().noneMatch(link -> link.rule() == rule));
        assertTrue(GraphBuilder.links(List.of(A, B), EnumSet.of(rule), Set.of(HiddenLink.of(2, 1, rule))).isEmpty());
    }

    @Test
    void publicMailDomainsAndOversizeGroupsDoNotLink() {
        Contact c = contact(3, null, null, "c@gmail.com");
        Contact d = contact(4, null, null, "d@gmail.com");
        assertTrue(GraphBuilder.links(List.of(c, d), EnumSet.allOf(LinkRule.class), Set.of()).isEmpty());
        List<Contact> crowd = new ArrayList<>();
        for (int i = 0; i <= GraphBuilder.MAX_GROUP; i++) {
            crowd.add(contact(i + 10, null, null, null, "everyone"));
        }
        assertTrue(GraphBuilder.links(crowd, EnumSet.allOf(LinkRule.class), Set.of()).isEmpty());
    }

    @Test
    void layoutIsDeterministicAndInsideTheCanvas() {
        List<Link> links = GraphBuilder.links(List.of(A, B), EnumSet.allOf(LinkRule.class), Set.of());
        Map<Long, String> labels = new LinkedHashMap<>();
        labels.put(2L, "Bob Alvarez");
        labels.put(1L, "Robert Alvarez");
        labels.put(3L, "Sofia Rossi");
        List<ForceLayout.Point> first = ForceLayout.layout(labels, links);
        assertEquals(first, ForceLayout.layout(new TreeMap<>(labels), links));
        assertTrue(first.stream().allMatch(p ->
                p.x() > 0 && p.x() < ForceLayout.WIDTH && p.y() > 0 && p.y() < ForceLayout.HEIGHT));
    }

    @Test
    void namesDoNotOverlapEvenWhenManyNodesStartTogether() {
        Map<Long, String> labels = new TreeMap<>();
        List<Contact> crowd = new ArrayList<>();
        for (long id = 1; id <= 20; id++) {
            labels.put(id, "Contact number " + id);
            crowd.add(contact(id, null, null, null, "team"));
        }
        List<Link> links = GraphBuilder.links(crowd, EnumSet.allOf(LinkRule.class), Set.of());
        List<ForceLayout.Point> points = ForceLayout.layout(labels, links);
        for (ForceLayout.Point a : points) {
            for (ForceLayout.Point b : points) {
                boolean apart = Math.abs(a.x() - b.x()) >= 150 || Math.abs(a.y() - b.y()) >= 49;
                assertTrue(a == b || apart, a + " overlaps " + b);
            }
        }
    }
}
