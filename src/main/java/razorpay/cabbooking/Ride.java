package razorpay.cabbooking;

public class Ride {
    private final String id;
    private final String riderId;
    private final Driver driver;
    private final Location pickup;
    private final Location drop;
    private RideStatus status;
    private double fare;

    public Ride(String id, String riderId, Driver driver, Location pickup, Location drop) {
        this.id = id;
        this.riderId = riderId;
        this.driver = driver;
        this.pickup = pickup;
        this.drop = drop;
        this.status = RideStatus.REQUESTED;
    }

    public String getId() {
        return id;
    }

    public String getRiderId() {
        return riderId;
    }

    public Driver getDriver() {
        return driver;
    }

    public Location getPickup() {
        return pickup;
    }

    public Location getDrop() {
        return drop;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        this.fare = fare;
    }

    @Override
    public String toString() {
        return String.format("Ride[%s] rider=%s driver=%s %s->%s status=%s fare=%.2f",
                id, riderId, driver, pickup, drop, status, fare);
    }
}
