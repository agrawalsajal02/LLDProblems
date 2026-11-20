package razorpay.cabbooking;

public class Location {
    private final double lat;
    private final double lon;

    public Location(double lat, double lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public double distanceTo(Location other) {
        double dLat = lat - other.lat;
        double dLon = lon - other.lon;
        return Math.sqrt(dLat * dLat + dLon * dLon); // Euclidean — good enough for an LLD round
    }

    @Override
    public String toString() {
        return String.format("(%.4f, %.4f)", lat, lon);
    }
}
