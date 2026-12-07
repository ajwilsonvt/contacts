package contacts.domain;

import java.util.Collections;
import java.util.List;

/** Two contacts that probably describe the same person, and why. */
public final class DuplicateSuggestion {

    private final Contact first;
    private final Contact second;
    private final double score;
    private final List<MatchReason> reasons;

    public DuplicateSuggestion(Contact first, Contact second, double score, List<MatchReason> reasons) {
        this.first = first;
        this.second = second;
        this.score = score;
        this.reasons = Collections.unmodifiableList(reasons);
    }

    public Contact getFirst() {
        return first;
    }

    public Contact getSecond() {
        return second;
    }

    /** Likelihood from 0 to 1, rounded to two decimals for display. */
    public double getScore() {
        return Math.round(score * 100) / 100.0;
    }

    public List<MatchReason> getReasons() {
        return reasons;
    }
}
