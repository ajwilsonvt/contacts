package contacts.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Finds likely duplicate contacts and explains each suggestion.
 *
 * Each pair is checked for independent signals (equivalent names, the same
 * phone or email, a shared organization). Weights combine as a noisy-OR,
 * score = 1 - (1 - w1)(1 - w2)..., so agreeing evidence raises confidence
 * without ever exceeding 1. Pairs at or above the threshold are suggested,
 * never merged: deciding is always left to the user.
 */
public final class DuplicateDetector {

    public static final double SUGGESTION_THRESHOLD = 0.5;
    private static final int MAX_COMPARED_NAME_LENGTH = 100;

    public List<DuplicateSuggestion> find(List<Contact> contacts, Set<ContactPair> dismissed) {
        List<DuplicateSuggestion> suggestions = new ArrayList<>();
        for (int i = 0; i < contacts.size(); i++) {
            for (int j = i + 1; j < contacts.size(); j++) {
                Contact a = contacts.get(i);
                Contact b = contacts.get(j);
                Contact first = a.getId() < b.getId() ? a : b;
                Contact second = first == a ? b : a;
                if (dismissed.contains(ContactPair.of(first.getId(), second.getId()))) {
                    continue;
                }
                List<MatchReason> reasons = compare(first, second);
                double score = score(reasons);
                if (score >= SUGGESTION_THRESHOLD) {
                    suggestions.add(new DuplicateSuggestion(first, second, score, reasons));
                }
            }
        }
        suggestions.sort(Comparator.comparingDouble((DuplicateSuggestion s) -> -s.getScore())
                .thenComparingLong(s -> s.getFirst().getId())
                .thenComparingLong(s -> s.getSecond().getId()));
        return suggestions;
    }

    /** Every signal shared by the two contacts, strongest name signal only. */
    public static List<MatchReason> compare(Contact a, Contact b) {
        List<MatchReason> reasons = new ArrayList<>();
        nameReason(a.getName(), b.getName(), reasons);

        String emailA = EmailNormalizer.key(a.getEmail());
        if (!emailA.isEmpty() && emailA.equals(EmailNormalizer.key(b.getEmail()))) {
            reasons.add(new MatchReason(MatchReason.Signal.SAME_EMAIL, emailA));
        }
        String phoneA = PhoneNormalizer.key(a.getPhone());
        if (!phoneA.isEmpty() && phoneA.equals(PhoneNormalizer.key(b.getPhone()))) {
            reasons.add(new MatchReason(MatchReason.Signal.SAME_PHONE,
                    a.getPhone() + " ≈ " + b.getPhone()));
        }
        String orgA = NameNormalizer.fold(a.getOrganization());
        if (!orgA.isEmpty() && orgA.equals(NameNormalizer.fold(b.getOrganization()))) {
            reasons.add(new MatchReason(MatchReason.Signal.SAME_ORGANIZATION, a.getOrganization()));
        }
        return reasons;
    }

    public static double score(List<MatchReason> reasons) {
        double missProbability = 1.0;
        for (MatchReason reason : reasons) {
            missProbability *= 1.0 - reason.getWeight();
        }
        return 1.0 - missProbability;
    }

    private static void nameReason(String nameA, String nameB, List<MatchReason> reasons) {
        String detail = nameA + " ≈ " + nameB;
        if (nameA.trim().equalsIgnoreCase(nameB.trim())) {
            reasons.add(new MatchReason(MatchReason.Signal.IDENTICAL_NAME, nameA.trim()));
            return;
        }
        String keyA = NameNormalizer.key(nameA);
        String keyB = NameNormalizer.key(nameB);
        if (keyA.isEmpty() || keyB.isEmpty()) {
            return;
        }
        if (keyA.equals(keyB)) {
            reasons.add(new MatchReason(MatchReason.Signal.EQUIVALENT_NAME, detail));
            return;
        }
        int allowed = Math.max(keyA.length(), keyB.length()) >= 10 ? 2 : 1;
        if (keyA.length() <= MAX_COMPARED_NAME_LENGTH && keyB.length() <= MAX_COMPARED_NAME_LENGTH
                && EditDistance.levenshtein(keyA, keyB) <= allowed) {
            reasons.add(new MatchReason(MatchReason.Signal.SIMILAR_NAME, detail));
        }
    }
}
