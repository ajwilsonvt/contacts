package contacts.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DuplicateDetectorTest {

    private static Contact contact(long id, String name, String org, String phone, String email) {
        return new Contact(id, name, org, phone, email, null, Collections.<String>emptyList(), Instant.EPOCH, Instant.EPOCH);
    }

    private static List<MatchReason.Signal> signals(Contact a, Contact b) {
        List<MatchReason.Signal> signals = new ArrayList<>();
        for (MatchReason reason : DuplicateDetector.compare(a, b)) {
            signals.add(reason.getSignal());
        }
        return signals;
    }

    @Test
    public void explainsEverySharedSignal() {
        Contact a = contact(1, "Robert Alvarez", "Northwind Labs", "(555) 010-0101", "rob@example.test");
        Contact b = contact(2, "Bob Alvarez", "northwind labs", "+1 555-010-0101", "ROB@example.test");
        assertEquals(Arrays.asList(MatchReason.Signal.EQUIVALENT_NAME, MatchReason.Signal.SAME_EMAIL,
                MatchReason.Signal.SAME_PHONE, MatchReason.Signal.SAME_ORGANIZATION), signals(a, b));
    }

    @Test
    public void typoAloneIsNotEnoughButTypoAndOrganizationIs() {
        Contact a = contact(1, "Katherine Moore", null, null, null);
        Contact b = contact(2, "Katharine Moore", null, null, null);
        assertTrue(DuplicateDetector.score(DuplicateDetector.compare(a, b)) < DuplicateDetector.SUGGESTION_THRESHOLD);

        Contact c = contact(3, "Katherine Moore", "Lakeside School", null, null);
        Contact d = contact(4, "Katharine Moore", "Lakeside School", null, null);
        assertTrue(DuplicateDetector.score(DuplicateDetector.compare(c, d)) >= DuplicateDetector.SUGGESTION_THRESHOLD);
    }

    @Test
    public void sharedOrganizationAloneIsNeverADuplicate() {
        Contact a = contact(1, "Mei Chen", "Harbor Clinic", null, null);
        Contact b = contact(2, "Jose Garcia", "Harbor Clinic", null, null);
        assertTrue(new DuplicateDetector().find(Arrays.asList(a, b), new HashSet<ContactPair>()).isEmpty());
    }

    @Test
    public void shortPhoneFragmentsDoNotMatch() {
        Contact a = contact(1, "A Person", null, "0101", null);
        Contact b = contact(2, "Someone Else", null, "0101", null);
        assertTrue(signals(a, b).isEmpty());
    }

    @Test
    public void dismissedPairsAreNotSuggestedAgain() {
        Contact a = contact(5, "Priya Raman", null, null, null);
        Contact b = contact(3, "Raman Priya", null, null, null);
        DuplicateDetector detector = new DuplicateDetector();
        List<DuplicateSuggestion> found = detector.find(Arrays.asList(a, b), new HashSet<ContactPair>());
        assertEquals(1, found.size());
        assertEquals(3L, found.get(0).getFirst().getId());
        assertTrue(detector.find(Arrays.asList(a, b), new HashSet<>(Arrays.asList(ContactPair.of(5, 3)))).isEmpty());
    }

    @Test
    public void scoresCombineAsNoisyOrAndStayBelowOne() {
        List<MatchReason> reasons = Arrays.asList(
                new MatchReason(MatchReason.Signal.IDENTICAL_NAME, "x"),
                new MatchReason(MatchReason.Signal.SAME_EMAIL, "x"),
                new MatchReason(MatchReason.Signal.SAME_PHONE, "x"));
        assertEquals(1 - 0.4 * 0.4 * 0.5, DuplicateDetector.score(reasons), 1e-9);
        assertTrue(DuplicateDetector.score(reasons) < 1.0);
    }

    @Test
    public void aContactCannotPairWithItself() {
        org.junit.jupiter.api.Assertions.assertThrows(InvalidFieldException.class, () -> ContactPair.of(7, 7));
    }
}
