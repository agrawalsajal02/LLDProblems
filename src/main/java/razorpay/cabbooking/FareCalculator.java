package razorpay.cabbooking;

/** Base fare + per-unit-distance rate — simple, deterministic, easy to reason about in an interview. */
public class FareCalculator {
    private static final double BASE_FARE = 50.0;
    private static final double RATE_PER_UNIT_DISTANCE = 12.0;

    public double calculate(Location pickup, Location drop) {
        double distance = pickup.distanceTo(drop);
        return BASE_FARE + distance * RATE_PER_UNIT_DISTANCE;
    }
}
