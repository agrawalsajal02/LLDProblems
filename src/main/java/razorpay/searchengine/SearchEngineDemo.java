package razorpay.searchengine;

import java.util.List;
import java.util.Set;

/**
 * Demo for: "In-memory Search Engine for a Tech Blog — add/remove documents,
 * search by words and tags, results ordered by relevance" (recurring Razorpay
 * machine-coding prompt, asked in at least 6 loops between Sep 2024 and Jun 2025).
 */
public class SearchEngineDemo {
    public static void main(String[] args) {
        SearchEngine engine = new SearchEngine();

        engine.addDocument(new Document("doc-1", "Understanding Java Concurrency",
                "Locks, atomics and the memory model explained for backend engineers",
                Set.of("java", "concurrency", "backend")));
        engine.addDocument(new Document("doc-2", "Designing Rate Limiters",
                "Sliding window and token bucket algorithms compared, with Java examples",
                Set.of("system-design", "java")));
        engine.addDocument(new Document("doc-3", "Intro to Kubernetes",
                "Pods, deployments and services — concurrency at the infrastructure layer",
                Set.of("infra", "kubernetes")));

        System.out.println("Total documents: " + engine.documentCount());

        System.out.println("\nSearch 'java concurrency' (no tag filter):");
        engine.search(List.of("java", "concurrency"), null).forEach(d -> System.out.println("  " + d));

        System.out.println("\nSearch 'concurrency' restricted to tag 'infra':");
        engine.search(List.of("concurrency"), List.of("infra")).forEach(d -> System.out.println("  " + d));

        System.out.println("\nRemoving doc-2, then re-running 'java' search:");
        engine.removeDocument("doc-2");
        engine.search(List.of("java"), null).forEach(d -> System.out.println("  " + d));
    }
}
