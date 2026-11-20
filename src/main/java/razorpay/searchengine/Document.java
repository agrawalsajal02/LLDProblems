package razorpay.searchengine;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** A blog post: id, title/body (tokenised into words) and a set of tags. */
public class Document {
    private final String id;
    private final String title;
    private final String body;
    private final Set<String> tags;
    private final Set<String> words;

    public Document(String id, String title, String body, Set<String> tags) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.tags = Collections.unmodifiableSet(new LinkedHashSet<>(tags));
        this.words = tokenize(title + " " + body);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public Set<String> getTags() {
        return tags;
    }

    public Set<String> getWords() {
        return words;
    }

    private static Set<String> tokenize(String text) {
        Set<String> tokens = new LinkedHashSet<>();
        for (String raw : text.toLowerCase().split("[^a-z0-9]+")) {
            if (!raw.isBlank()) {
                tokens.add(raw);
            }
        }
        return tokens;
    }

    @Override
    public String toString() {
        return "Document{" + id + ", title='" + title + "', tags=" + tags + "}";
    }
}
