package razorpay.versioncontrol;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * A deliberately small, in-memory Git-alike covering exactly the verbs the
 * prompt named: init, add, commit, checkout, reset, status, log, diff.
 *
 * Model: workingDirectory (current file contents) + stagingArea (next commit's
 * contents) + a linear commit history with HEAD pointing at the latest commit.
 */
public class Repository {

    private final Map<String, String> workingDirectory = new LinkedHashMap<>();
    private final Map<String, String> stagingArea = new LinkedHashMap<>();
    private final List<Commit> commits = new ArrayList<>();
    private String head; // commit id of the current HEAD, or null before the first commit
    private boolean initialized = false;

    /** git init */
    public void init() {
        workingDirectory.clear();
        stagingArea.clear();
        commits.clear();
        head = null;
        initialized = true;
    }

    /** Simulates editing/creating a file in the working directory (precedes `add`). */
    public void writeFile(String filename, String content) {
        ensureInitialized();
        workingDirectory.put(filename, content);
    }

    public void deleteFile(String filename) {
        ensureInitialized();
        workingDirectory.remove(filename);
    }

    /** git add <file> — copies the working-directory version of the file into the staging area. */
    public void add(String filename) {
        ensureInitialized();
        if (!workingDirectory.containsKey(filename)) {
            stagingArea.remove(filename); // staged deletion
            return;
        }
        stagingArea.put(filename, workingDirectory.get(filename));
    }

    public void addAll() {
        ensureInitialized();
        stagingArea.clear();
        stagingArea.putAll(workingDirectory);
    }

    /** git commit -m <message> — snapshots the staging area as a new commit and advances HEAD. */
    public Commit commit(String message) {
        ensureInitialized();
        if (stagingArea.isEmpty() && !commits.isEmpty()) {
            throw new IllegalStateException("Nothing to commit — staging area is empty");
        }
        Map<String, String> snapshot = new LinkedHashMap<>(stagingArea);
        String id = hash(message + snapshot + System.nanoTime());
        Commit commit = new Commit(id, message, head, snapshot);
        commits.add(commit);
        head = id;
        return commit;
    }

    /** git checkout <commitId> — replaces the working directory with that commit's snapshot, moves HEAD. */
    public void checkout(String commitId) {
        ensureInitialized();
        Commit target = findCommit(commitId);
        workingDirectory.clear();
        workingDirectory.putAll(target.getSnapshot());
        stagingArea.clear();
        stagingArea.putAll(target.getSnapshot());
        head = target.getId();
    }

    /** git reset <commitId> — moves HEAD (and the index/working dir, i.e. a "--hard" reset) back to that commit. */
    public void reset(String commitId) {
        ensureInitialized();
        Commit target = findCommit(commitId);
        int idx = commits.indexOf(target);
        // Drop every commit that came after the target — a hard rollback.
        while (commits.size() - 1 > idx) {
            commits.remove(commits.size() - 1);
        }
        checkout(target.getId());
    }

    /** git status — classifies every file the repo knows about. */
    public Map<String, FileStatus> status() {
        ensureInitialized();
        Map<String, String> committed = head == null ? Map.of() : findCommit(head).getSnapshot();
        Map<String, FileStatus> result = new TreeMap<>();

        Set<String> allFiles = new LinkedHashSet<>();
        allFiles.addAll(workingDirectory.keySet());
        allFiles.addAll(stagingArea.keySet());
        allFiles.addAll(committed.keySet());

        for (String file : allFiles) {
            boolean inWorking = workingDirectory.containsKey(file);
            boolean inStaging = stagingArea.containsKey(file);
            boolean inCommit = committed.containsKey(file);

            String workingContent = workingDirectory.get(file);
            String stagedContent = stagingArea.get(file);
            String committedContent = committed.get(file);

            FileStatus status;
            if (inStaging && !inCommit) {
                status = FileStatus.STAGED_NEW;
            } else if (inStaging && !stagedContent.equals(committedContent)) {
                status = FileStatus.STAGED_MODIFIED;
            } else if (!inWorking && inCommit) {
                status = FileStatus.DELETED_NOT_STAGED;
            } else if (inWorking && !inCommit && !inStaging) {
                status = FileStatus.UNTRACKED;
            } else if (inWorking && inCommit && !workingContent.equals(committedContent)) {
                // Working copy diverges from the last commit, and staging (if present) matches the commit —
                // i.e. the edit hasn't been staged yet.
                status = FileStatus.MODIFIED_NOT_STAGED;
            } else {
                continue; // file is clean — identical across working dir, staging area and HEAD
            }
            result.put(file, status);
        }
        return result;
    }

    /** git log — newest first. */
    public List<Commit> log() {
        ensureInitialized();
        List<Commit> reversed = new ArrayList<>(commits);
        java.util.Collections.reverse(reversed);
        return reversed;
    }

    /** git diff <fromCommitId> <toCommitId> — line-style added/removed/changed file report. */
    public List<String> diff(String fromCommitId, String toCommitId) {
        ensureInitialized();
        Map<String, String> from = findCommit(fromCommitId).getSnapshot();
        Map<String, String> to = findCommit(toCommitId).getSnapshot();

        List<String> lines = new ArrayList<>();
        Set<String> allFiles = new LinkedHashSet<>();
        allFiles.addAll(from.keySet());
        allFiles.addAll(to.keySet());

        for (String file : allFiles) {
            String before = from.get(file);
            String after = to.get(file);
            if (before == null) {
                lines.add("+ " + file + " (added)");
            } else if (after == null) {
                lines.add("- " + file + " (removed)");
            } else if (!before.equals(after)) {
                lines.add("~ " + file + " (modified): \"" + before + "\" -> \"" + after + "\"");
            }
        }
        return lines;
    }

    public Map<String, String> getWorkingDirectory() {
        return new LinkedHashMap<>(workingDirectory);
    }

    private Commit findCommit(String id) {
        return commits.stream().filter(c -> c.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No such commit: " + id));
    }

    private void ensureInitialized() {
        if (!initialized) {
            throw new IllegalStateException("Repository not initialised — call init() first");
        }
    }

    private static String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 4; i++) { // short hash, like `git log --oneline`
                sb.append(String.format("%02x", bytes[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }
}
