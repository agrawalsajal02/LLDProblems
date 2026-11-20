package companiesProblem.rippling.deliverySystem.refactoredFinal.bigdecimal.phase1;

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

    public Delivery(int id, int driverId, LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.driverId = driverId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public BigDecimal calculateCost(BigDecimal hourlyRate) {
        if (!endTime.isAfter(startTime)) {
            return BigDecimal.ZERO.setScale(2);
        }

        BigDecimal durationInMillis = BigDecimal.valueOf(Duration.between(startTime, endTime).toMillis());
        return hourlyRate.multiply(durationInMillis)
                .divide(MILLIS_PER_HOUR, 2, RoundingMode.HALF_UP);
    }
}
