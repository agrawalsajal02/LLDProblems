package razorpay.wallet;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction {
    private final String id;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final String reference;
    private final Instant timestamp;

    public Transaction(String id, TransactionType type, BigDecimal amount, BigDecimal balanceAfter, String reference) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.reference = reference;
        this.timestamp = Instant.now();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s%-6s amount=%-8s balanceAfter=%-8s ref=%s",
                timestamp, id, type, "", amount, balanceAfter, reference);
    }
}
