package contacts.service;

import contacts.data.ContactRepository;
import contacts.data.GraphSettingsRepository;
import contacts.domain.Contact;
import contacts.domain.ForceLayout;
import contacts.domain.GraphBuilder;
import contacts.domain.HiddenLink;
import contacts.domain.Link;
import contacts.domain.LinkRule;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Builds the relationship graph and stores the user's choices about it. */
@Service
public class GraphService {

    public record Rule(LinkRule id, String label, boolean enabled) {
    }

    public record Node(long id, String name, int x, int y) {
    }

    public record Graph(List<Rule> rules, List<Node> nodes, List<Link> links, List<HiddenLink> hidden,
                        int width, int height) {
    }

    private final ContactRepository contacts;
    private final GraphSettingsRepository settings;

    public GraphService(ContactRepository contacts, GraphSettingsRepository settings) {
        this.contacts = contacts;
        this.settings = settings;
    }

    @Transactional(readOnly = true)
    public Graph graph() {
        List<Contact> all = contacts.findAll();
        Set<LinkRule> enabled = settings.enabledRules();
        Set<HiddenLink> hidden = settings.hidden();
        List<Link> links = GraphBuilder.links(all, enabled, hidden);
        Map<Long, Contact> byId = all.stream().collect(Collectors.toMap(Contact::getId, Function.identity()));
        List<Node> nodes = ForceLayout.layout(all.stream().collect(Collectors.toMap(Contact::getId, Contact::getName)), links).stream()
                .map(point -> new Node(point.id(), byId.get(point.id()).getName(), point.x(), point.y()))
                .toList();
        List<Rule> rules = Arrays.stream(LinkRule.values())
                .map(rule -> new Rule(rule, rule.label(), enabled.contains(rule)))
                .toList();
        List<HiddenLink> hiddenList = hidden.stream()
                .sorted(Comparator.comparingLong(HiddenLink::firstId).thenComparingLong(HiddenLink::secondId)
                        .thenComparing(HiddenLink::rule))
                .toList();
        return new Graph(rules, nodes, links, hiddenList, ForceLayout.WIDTH, ForceLayout.HEIGHT);
    }

    @Transactional
    public void setRule(LinkRule rule, boolean enabled) {
        settings.setEnabled(rule, enabled);
    }

    @Transactional
    public void hide(HiddenLink link) {
        if (contacts.findById(link.firstId()) == null) {
            throw new NotFoundException(link.firstId());
        }
        if (contacts.findById(link.secondId()) == null) {
            throw new NotFoundException(link.secondId());
        }
        settings.hide(link);
    }

    @Transactional
    public void show(HiddenLink link) {
        settings.show(link);
    }
}
