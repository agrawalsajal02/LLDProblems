package razorpay.splitwise;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class Expense {
    private final String id;
    private final String paidBy;
    private final BigDecimal amount;
    private final String description;
    private final List<String> participants;
    private final Map<String, BigDecimal> shareByParticipant;

    public Expense(String id, String paidBy, BigDecimal amount, String description,
                   List<String> participants, Map<String, BigDecimal> shareByParticipant) {
        this.id = id;
        this.paidBy = paidBy;
        this.amount = amount;
        this.description = description;
        this.participants = participants;
        this.shareByParticipant = shareByParticipant;
    }

    public String getId() {
        return id;
    }

    public String getPaidBy() {
        return paidBy;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getParticipants() {
        return participants;
    }

    public Map<String, BigDecimal> getShareByParticipant() {
        return shareByParticipant;
    }

    @Override
    public String toString() {
        return String.format("Expense[%s] '%s' amount=%s paidBy=%s shares=%s",
                id, description, amount, paidBy, shareByParticipant);
    }
}
