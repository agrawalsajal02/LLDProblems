package companiesProblem.rippling.deliverySystem.refactoredFinal.bigdecimal.phase2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class Delivery {
    private static final BigDecimal MILLIS_PER_HOUR = BigDecimal.valueOf(3_600_000);

    int id;
    int driverId;
    LocalDateTime startTime;
    LocalDateTime endTime;
    LocalDateTime settledUpToTime;

    public Delivery(int id, int driverId, LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.driverId = driverId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.settledUpToTime = startTime;
    }

    public BigDecimal getUnsettledCost(LocalDateTime upToTime, BigDecimal hourlyRate) {
        LocalDateTime effectiveEnd = min(endTime, upToTime);
        if (!effectiveEnd.isAfter(settledUpToTime)) {
            return BigDecimal.ZERO.setScale(2);
        }

        BigDecimal durationInMillis = BigDecimal.valueOf(Duration.between(settledUpToTime, effectiveEnd).toMillis());
        return hourlyRate.multiply(durationInMillis)
                .divide(MILLIS_PER_HOUR, 2, RoundingMode.HALF_UP);
    }

    public void markSettled(LocalDateTime upToTime) {
        LocalDateTime effectiveEnd = min(endTime, upToTime);
        if (effectiveEnd.isAfter(settledUpToTime)) {
            settledUpToTime = effectiveEnd;
        }
    }

    public boolean hasUnsettledTime() {
        return settledUpToTime.isBefore(endTime);
    }

    private LocalDateTime min(LocalDateTime first, LocalDateTime second) {
        return first.isBefore(second) ? first : second;
    }
}
