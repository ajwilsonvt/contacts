package contacts.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class NormalizerTest {

    @Test
    public void nameKeysIgnoreAccentsCaseOrderAndNicknames() {
        String[][] equivalent = {
                {"José García", "jose garcia"},
                {"García, José", "Jose Garcia"},
                {"Bob Alvarez", "Robert Alvarez"},
                {"Liam O'Connor", "William OConnor"},
                {"  Priya   Raman ", "Raman Priya"},
                {"Zoë Ångström", "Zoe Angstrom"},
        };
        for (String[] pair : equivalent) {
            assertEquals(NameNormalizer.key(pair[0]), NameNormalizer.key(pair[1]), pair[0] + " vs " + pair[1]);
        }
    }

    @Test
    public void phoneKeysDropFormattingAndNorthAmericanPrefix() {
        assertEquals("5550100101", PhoneNormalizer.key("(555) 010-0101"));
        assertEquals("5550100101", PhoneNormalizer.key("+1 555.010.0101"));
        assertEquals("445550100", PhoneNormalizer.key("+44 555 0100"));
        assertEquals("", PhoneNormalizer.key("555-01"));
        assertEquals("", PhoneNormalizer.key(null));
    }

    @Test
    public void emailKeysAreCaseInsensitive() {
        assertEquals("jose.garcia@example.test", EmailNormalizer.key("  JOSE.Garcia@Example.TEST "));
    }

    @Test
    public void tagsAreNormalizedSortedAndUnique() {
        assertEquals(java.util.Arrays.asList("book-club", "work"),
                Tags.normalize(java.util.Arrays.asList(" Work", "book club", "work", "", null)));
    }

    @Test
    public void tagsRejectPunctuation() {
        org.junit.jupiter.api.Assertions.assertThrows(InvalidFieldException.class, () -> Tags.normalize(java.util.Arrays.asList("<script>")));
    }
}
