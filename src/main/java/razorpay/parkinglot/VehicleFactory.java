package razorpay.parkinglot;

/** Factory pattern: centralises vehicle creation so callers never use `new Vehicle(...)` directly. */
public final class VehicleFactory {

    private VehicleFactory() {
    }

    public static Vehicle create(VehicleType type, String licensePlate) {
        if (type == null || licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("type and licensePlate are required");
        }
        switch (type) {
            case SEDAN:
            case COMPACT:
                return new Vehicle(licensePlate, type);
            default:
                throw new IllegalArgumentException("Unsupported vehicle type: " + type);
        }
    }
}
