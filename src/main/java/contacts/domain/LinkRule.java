package contacts.domain;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * The registry of reasons two contacts are connected. Each rule reduces a
 * contact to keys; contacts sharing a key are linked, and the key's label says why.
 */
public enum LinkRule {

    SHARED_ORGANIZATION("Same organization", c -> keyed(NameNormalizer.fold(c.getOrganization()), c.getOrganization())),
    SHARED_TAG("Shared tag", c -> c.getTags().stream().map(tag -> new Key(tag, tag)).toList()),
    SHARED_EMAIL_DOMAIN("Same email domain", c -> LinkRule.domain(c.getEmail())),
    SHARED_PHONE("Same phone number", c -> keyed(PhoneNormalizer.key(c.getPhone()), c.getPhone()));

    /** A value contacts can share, with the text shown to the user. */
    public record Key(String value, String label) {
    }

    private static final Set<String> PUBLIC_MAIL = Set.of(
            "gmail.com", "googlemail.com", "yahoo.com", "outlook.com", "hotmail.com", "live.com", "msn.com",
            "icloud.com", "me.com", "mac.com", "aol.com", "proton.me", "protonmail.com", "gmx.com",
            "mail.com", "fastmail.com", "yandex.com", "zoho.com");

    private final String label;
    private final Function<Contact, List<Key>> keys;

    LinkRule(String label, Function<Contact, List<Key>> keys) {
        this.label = label;
        this.keys = keys;
    }

    public String label() {
        return label;
    }

    public List<Key> keys(Contact contact) {
        return keys.apply(contact);
    }

    private static List<Key> keyed(String value, String label) {
        return value.isEmpty() ? List.of() : List.of(new Key(value, label));
    }

    private static List<Key> domain(String email) {
        String address = EmailNormalizer.key(email);
        String domain = address.substring(address.lastIndexOf('@') + 1);
        return address.indexOf('@') < 0 || PUBLIC_MAIL.contains(domain) ? List.of() : keyed(domain, domain);
    }
}
