package razorpay.parkinglot;

import java.util.EnumMap;
import java.util.Map;

/** Simple per-hour (rounded up) fee calculation, rate varies by vehicle type. */
public class FeeCalculator {

    private final Map<VehicleType, Double> hourlyRate = new EnumMap<>(VehicleType.class);

    public FeeCalculator() {
        hourlyRate.put(VehicleType.COMPACT, 20.0);
        hourlyRate.put(VehicleType.SEDAN, 30.0);
    }

    public double calculateFee(Ticket ticket, long exitTimeMillis) {
        long durationMillis = Math.max(0, exitTimeMillis - ticket.getEntryTimeMillis());
        long hours = (long) Math.ceil(durationMillis / (1000.0 * 60 * 60));
        hours = Math.max(1, hours); // minimum charge: 1 hour
        return hours * hourlyRate.get(ticket.getVehicle().getType());
    }
}
