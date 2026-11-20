package razorpay.searchengine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory search engine for a tech blog — the most-repeated Razorpay machine-coding
 * prompt. This implements the common core asked across its variants:
 *   - addDocument / removeDocument
 *   - search by keyword(s) and/or tag(s)
 *   - results ranked by relevance (matching-word count, then by document "frequency"/recency)
 *
 * Inverted indices on words and tags give close-to-O(1) candidate lookup per term,
 * matching the "fast lookup" requirement called out in several variants.
 */
public class SearchEngine {

    private final Map<String, Document> documentsById = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> wordIndex = new ConcurrentHashMap<>(); // word -> doc ids
    private final Map<String, Set<String>> tagIndex = new ConcurrentHashMap<>();  // tag  -> doc ids

    public synchronized void addDocument(Document doc) {
        documentsById.put(doc.getId(), doc);
        for (String word : doc.getWords()) {
            wordIndex.computeIfAbsent(word, w -> new HashSet<>()).add(doc.getId());
        }
        for (String tag : doc.getTags()) {
            tagIndex.computeIfAbsent(tag.toLowerCase(), t -> new HashSet<>()).add(doc.getId());
        }
    }

    public synchronized boolean removeDocument(String docId) {
        Document doc = documentsById.remove(docId);
        if (doc == null) {
            return false;
        }
        for (String word : doc.getWords()) {
            Set<String> ids = wordIndex.get(word);
            if (ids != null) {
                ids.remove(docId);
                if (ids.isEmpty()) wordIndex.remove(word);
            }
        }
        for (String tag : doc.getTags()) {
            Set<String> ids = tagIndex.get(tag.toLowerCase());
            if (ids != null) {
                ids.remove(docId);
                if (ids.isEmpty()) tagIndex.remove(tag.toLowerCase());
            }
        }
        return true;
    }

    /**
     * Searches by free-text keywords (matched against words in the index) optionally
     * narrowed down to a set of tags. Results are ranked by number of matching keywords
     * (descending), tie-broken by document id for determinism.
     */
    public List<Document> search(List<String> keywords, List<String> tags) {
        Set<String> candidateIds = candidatesFromTags(tags);

        Map<String, Integer> matchScore = new HashMap<>();
        for (String rawKeyword : keywords) {
            String keyword = rawKeyword.toLowerCase();
            Set<String> ids = wordIndex.getOrDefault(keyword, Set.of());
            for (String id : ids) {
                if (candidateIds == null || candidateIds.contains(id)) {
                    matchScore.merge(id, 1, Integer::sum);
                }
            }
        }

        // If no keywords were given, fall back to all tag-matching documents.
        if (keywords.isEmpty() && candidateIds != null) {
            for (String id : candidateIds) {
                matchScore.putIfAbsent(id, 0);
            }
        }

        List<Document> results = new ArrayList<>();
        matchScore.entrySet().stream()
                .sorted((a, b) -> {
                    int byScore = b.getValue() - a.getValue();
                    return byScore != 0 ? byScore : a.getKey().compareTo(b.getKey());
                })
                .forEach(e -> results.add(documentsById.get(e.getKey())));
        return results;
    }

    private Set<String> candidatesFromTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null; // null == "no tag filter"
        }
        Set<String> result = new HashSet<>();
        for (String tag : tags) {
            result.addAll(tagIndex.getOrDefault(tag.toLowerCase(), Set.of()));
        }
        return result;
    }

    public int documentCount() {
        return documentsById.size();
    }
}
