package contacts.domain;

/** One piece of evidence that two contacts describe the same person. */
public final class MatchReason {

    /** The kinds of evidence, each with the weight it contributes to the score. */
    public enum Signal {
        IDENTICAL_NAME(0.60, "Identical names"),
        EQUIVALENT_NAME(0.55, "Names match ignoring accents, case, word order and nicknames"),
        SIMILAR_NAME(0.40, "Names differ by a small typo"),
        SAME_EMAIL(0.60, "Same email address"),
        SAME_PHONE(0.50, "Same phone number once formatting is removed"),
        SAME_ORGANIZATION(0.20, "Same organization");

        private final double weight;
        private final String label;

        Signal(double weight, String label) {
            this.weight = weight;
            this.label = label;
        }

        public double weight() {
            return weight;
        }

        public String label() {
            return label;
        }
    }

    private final Signal signal;
    private final String detail;

    public MatchReason(Signal signal, String detail) {
        this.signal = signal;
        this.detail = detail;
    }

    public Signal getSignal() {
        return signal;
    }

    public String getLabel() {
        return signal.label();
    }

    /** The concrete values that matched, e.g. "Bob Alvarez ≈ Robert Alvarez". */
    public String getDetail() {
        return detail;
    }

    public double getWeight() {
        return signal.weight();
    }
}
