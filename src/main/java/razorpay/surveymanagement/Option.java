package razorpay.surveymanagement;

/** A weighted answer choice, e.g. ("Very good", 5), ("Good", 3), ("Poor", 1). */
public class Option {
    private final String label;
    private final int weight;

    public Option(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return label + "(" + weight + ")";
    }
}
