package contacts.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Derives links from contacts under the enabled rules. Deterministic and pure. */
public final class GraphBuilder {

    /** A larger group says little about any pair and would draw hundreds of lines. */
    public static final int MAX_GROUP = 25;

    private GraphBuilder() {
    }

    public static List<Link> links(List<Contact> contacts, Set<LinkRule> enabled, Set<HiddenLink> hidden) {
        List<Contact> ordered = contacts.stream().sorted(Comparator.comparingLong(Contact::getId)).toList();
        List<Link> links = new ArrayList<>();
        for (LinkRule rule : LinkRule.values()) {
            if (!enabled.contains(rule)) {
                continue;
            }
            Map<String, List<Contact>> groups = new TreeMap<>();
            Map<String, String> labels = new TreeMap<>();
            for (Contact contact : ordered) {
                for (LinkRule.Key key : rule.keys(contact)) {
                    groups.computeIfAbsent(key.value(), value -> new ArrayList<>()).add(contact);
                    labels.putIfAbsent(key.value(), key.label());
                }
            }
            groups.forEach((value, members) -> {
                if (members.size() > MAX_GROUP) {
                    return;
                }
                for (int i = 0; i < members.size(); i++) {
                    for (int j = i + 1; j < members.size(); j++) {
                        long a = members.get(i).getId();
                        long b = members.get(j).getId();
                        if (!hidden.contains(new HiddenLink(a, b, rule))) {
                            links.add(new Link(a, b, rule, labels.get(value)));
                        }
                    }
                }
            });
        }
        links.sort(Comparator.comparingLong(Link::firstId).thenComparingLong(Link::secondId)
                .thenComparing(Link::rule).thenComparing(Link::detail));
        return links;
    }
}
