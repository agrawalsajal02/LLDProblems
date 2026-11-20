package razorpay.cabbooking;

public class Driver {
    private final String id;
    private final String name;
    private final String vehicleNumber;
    private Location currentLocation;
    private boolean available = true;

    public Driver(String id, String name, String vehicleNumber, Location currentLocation) {
        this.id = id;
        this.name = name;
        this.vehicleNumber = vehicleNumber;
        this.currentLocation = currentLocation;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(Location location) {
        this.currentLocation = location;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return name + "(" + vehicleNumber + ")";
    }
}
