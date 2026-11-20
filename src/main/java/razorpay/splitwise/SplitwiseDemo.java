package razorpay.splitwise;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Demo for: "In-memory Splitwise / expense-sharing app — equal split, balances, extensible" (SSE, Dec 2024). */
public class SplitwiseDemo {
    public static void main(String[] args) {
        ExpenseService service = new ExpenseService();
        SplitStrategy equalSplit = new EqualSplitStrategy();

        service.addExpense("alice", new BigDecimal("300.00"), "Dinner",
                List.of("alice", "bob", "carol"), equalSplit);
        service.addExpense("bob", new BigDecimal("90.00"), "Cab ride",
                List.of("alice", "bob"), equalSplit);

        System.out.println("All expenses:");
        service.allExpenses().forEach(e -> System.out.println("  " + e));

        System.out.println("\nNet balances (positive = this user owes the other; negative = is owed):");
        for (String user : List.of("alice", "bob", "carol")) {
            Map<String, BigDecimal> balances = service.balancesFor(user);
            System.out.println("  " + user + " -> " + balances);
        }
    }
}
