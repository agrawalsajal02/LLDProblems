package razorpay.splitwise;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Strategy interface so the "extensible for future split types" requirement is
 * satisfied — EqualSplitStrategy is the one actually asked for; PercentageSplitStrategy
 * shows how a new strategy plugs in without touching ExpenseService.
 */
public interface SplitStrategy {
    /** @return how much each participant in {@code participants} owes, summing to {@code totalAmount}. */
    Map<String, BigDecimal> split(BigDecimal totalAmount, List<String> participants);
}
