package razorpay.splitwise;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Splits the bill evenly; any rounding remainder is assigned to the first participant (the payer convention). */
public class EqualSplitStrategy implements SplitStrategy {

    @Override
    public Map<String, BigDecimal> split(BigDecimal totalAmount, List<String> participants) {
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("Need at least one participant to split an expense");
        }
        int n = participants.size();
        BigDecimal share = totalAmount.divide(BigDecimal.valueOf(n), 2, RoundingMode.FLOOR);
        BigDecimal distributed = share.multiply(BigDecimal.valueOf(n));
        BigDecimal remainder = totalAmount.subtract(distributed);

        Map<String, BigDecimal> shares = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            BigDecimal amount = (i == 0) ? share.add(remainder) : share;
            shares.put(participants.get(i), amount);
        }
        return shares;
    }
}
