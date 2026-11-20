package razorpay.surveymanagement;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A survey question with weighted options.
 *
 * Concurrency: many users may submit a response to the same question at the same
 * time — we keep per-option atomic counters instead of a shared mutable total, so
 * concurrent submissions never race or lose updates.
 */
public class Question {
    private final String id;
    private final String text;
    private final List<Option> options;
    private final Map<String, AtomicLong> responseCountByOptionLabel = new ConcurrentHashMap<>();

    public Question(String id, String text, List<Option> options) {
        this.id = id;
        this.text = text;
        this.options = options;
        for (Option option : options) {
            responseCountByOptionLabel.put(option.getLabel(), new AtomicLong(0));
        }
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public List<Option> getOptions() {
        return options;
    }

    /** Thread-safe: records one response for the given option, regardless of how many callers race here. */
    public void recordResponse(String optionLabel) {
        AtomicLong counter = responseCountByOptionLabel.get(optionLabel);
        if (counter == null) {
            throw new IllegalArgumentException("Unknown option '" + optionLabel + "' for question " + id);
        }
        counter.incrementAndGet();
    }

    public long totalResponses() {
        return responseCountByOptionLabel.values().stream().mapToLong(AtomicLong::get).sum();
    }

    /** Average rating = sum(weight * count) / totalResponses, i.e. the weighted mean of all answers so far. */
    public double averageRating() {
        long total = totalResponses();
        if (total == 0) {
            return 0.0;
        }
        long weightedSum = 0;
        for (Option option : options) {
            weightedSum += (long) option.getWeight() * responseCountByOptionLabel.get(option.getLabel()).get();
        }
        return weightedSum / (double) total;
    }
}
