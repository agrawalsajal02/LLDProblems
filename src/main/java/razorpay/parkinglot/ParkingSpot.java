package razorpay.parkinglot;

public class ParkingSpot {
    private final int spotId;
    private final VehicleType supportedType;
    private Vehicle parkedVehicle;

    public ParkingSpot(int spotId, VehicleType supportedType) {
        this.spotId = spotId;
        this.supportedType = supportedType;
    }

    public int getSpotId() {
        return spotId;
    }

    public VehicleType getSupportedType() {
        return supportedType;
    }

    public boolean isFree() {
        return parkedVehicle == null;
    }

    public boolean canFit(Vehicle vehicle) {
        return isFree() && supportedType == vehicle.getType();
    }

    public void park(Vehicle vehicle) {
        if (!isFree()) {
            throw new IllegalStateException("Spot " + spotId + " is already occupied");
        }
        this.parkedVehicle = vehicle;
    }

    public Vehicle vacate() {
        Vehicle v = parkedVehicle;
        this.parkedVehicle = null;
        return v;
    }

    @Override
    public String toString() {
        return "Spot#" + spotId + "(" + supportedType + ", " + (isFree() ? "free" : "occupied by " + parkedVehicle) + ")";
    }
}
