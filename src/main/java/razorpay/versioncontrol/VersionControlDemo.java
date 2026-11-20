package razorpay.versioncontrol;

import java.util.List;
import java.util.Map;

/**
 * Demo for: "Version Control System like Git — init/add/checkout/commit/reset/
 * status/log/diff" (SDE-2 OA, Oct 2025; also Senior SE, Oct 2024 with rollback emphasis).
 */
public class VersionControlDemo {
    public static void main(String[] args) {
        Repository repo = new Repository();
        repo.init();

        repo.writeFile("README.md", "Hello world");
        repo.add("README.md");
        Commit c1 = repo.commit("Initial commit");
        System.out.println("Committed " + c1.getId() + ": " + c1.getMessage());

        repo.writeFile("App.java", "class App {}");
        repo.add("App.java");
        repo.writeFile("README.md", "Hello world v2");
        repo.add("README.md");
        Commit c2 = repo.commit("Add App.java, update README");
        System.out.println("Committed " + c2.getId() + ": " + c2.getMessage());

        repo.writeFile("README.md", "Hello world v3 (uncommitted)");
        System.out.println("\nstatus (after editing README without staging):");
        repo.status().forEach((file, status) -> System.out.println("  " + file + " -> " + status));

        System.out.println("\nlog (newest first):");
        for (Commit c : repo.log()) {
            System.out.println("  " + c.getId() + "  " + c.getMessage() + "  files=" + c.getSnapshot().keySet());
        }

        System.out.println("\ndiff(c1 -> c2):");
        repo.diff(c1.getId(), c2.getId()).forEach(line -> System.out.println("  " + line));

        System.out.println("\ncheckout(c1) -> working directory becomes:");
        repo.checkout(c1.getId());
        System.out.println("  " + repo.getWorkingDirectory());

        System.out.println("\nreset(c1) drops commit c2 entirely; log now:");
        repo.reset(c1.getId());
        for (Commit c : repo.log()) {
            System.out.println("  " + c.getId() + "  " + c.getMessage());
        }
    }
}
