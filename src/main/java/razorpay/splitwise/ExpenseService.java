package razorpay.splitwise;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory Splitwise-style ledger.
 * Tracks pairwise net balances and lets you add expenses with a pluggable split strategy
 * (equal split is what the prompt asks for; the strategy can be swapped per expense).
 */
public class ExpenseService {

    private final List<Expense> expenses = new ArrayList<>();
    // balances.get(A).get(B) = amount that A owes B (net). Always kept consistent: bal[A][B] == -bal[B][A].
    private final Map<String, Map<String, BigDecimal>> balances = new LinkedHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(1);

    public synchronized Expense addExpense(String paidBy, BigDecimal amount, String description,
                                            List<String> participants, SplitStrategy strategy) {
        Map<String, BigDecimal> shares = strategy.split(amount, participants);
        Expense expense = new Expense("EXP-" + sequence.getAndIncrement(), paidBy, amount, description,
                new ArrayList<>(participants), shares);
        expenses.add(expense);

        // Everyone except the payer owes their share to the payer.
        for (Map.Entry<String, BigDecimal> entry : shares.entrySet()) {
            String participant = entry.getKey();
            if (participant.equals(paidBy)) {
                continue;
            }
            adjust(participant, paidBy, entry.getValue());
        }
        return expense;
    }

    /** Records that `from` owes `to` an additional `amount` (net of any existing balance the other way). */
    private void adjust(String from, String to, BigDecimal amount) {
        BigDecimal current = netOwed(from, to);
        BigDecimal updated = current.add(amount);
        setOwed(from, to, updated.max(BigDecimal.ZERO));
        setOwed(to, from, updated.negate().max(BigDecimal.ZERO));
    }

    private BigDecimal netOwed(String from, String to) {
        return balances.getOrDefault(from, Map.of()).getOrDefault(to, BigDecimal.ZERO)
                .subtract(balances.getOrDefault(to, Map.of()).getOrDefault(from, BigDecimal.ZERO));
    }

    private void setOwed(String from, String to, BigDecimal amount) {
        balances.computeIfAbsent(from, k -> new LinkedHashMap<>()).put(to, amount);
    }

    /** @return how much {@code user} owes each other user (positive) or is owed by them (negative). */
    public synchronized Map<String, BigDecimal> balancesFor(String user) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (String other : allUsers()) {
            if (other.equals(user)) {
                continue;
            }
            BigDecimal owesOther = balances.getOrDefault(user, Map.of()).getOrDefault(other, BigDecimal.ZERO);
            BigDecimal owedByOther = balances.getOrDefault(other, Map.of()).getOrDefault(user, BigDecimal.ZERO);
            BigDecimal net = owesOther.subtract(owedByOther);
            if (net.signum() != 0) {
                result.put(other, net);
            }
        }
        return result;
    }

    private List<String> allUsers() {
        List<String> users = new ArrayList<>();
        for (Expense e : expenses) {
            for (String p : e.getParticipants()) {
                if (!users.contains(p)) {
                    users.add(p);
                }
            }
            if (!users.contains(e.getPaidBy())) {
                users.add(e.getPaidBy());
            }
        }
        return users;
    }

    public synchronized List<Expense> allExpenses() {
        return new ArrayList<>(expenses);
    }
}
