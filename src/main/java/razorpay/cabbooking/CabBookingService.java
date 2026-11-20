package razorpay.cabbooking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implements the prompt's core lifecycle: register driver/rider, request a ride
 * (matched to the nearest available driver), fare calculation, and the
 * REQUESTED -> ONGOING -> COMPLETED ride lifecycle.
 */
public class CabBookingService {
    private final Map<String, Driver> drivers = new HashMap<>();
    private final Map<String, Ride> rides = new HashMap<>();
    private final FareCalculator fareCalculator = new FareCalculator();
    private final AtomicInteger rideSequence = new AtomicInteger(1);

    public Driver registerDriver(String id, String name, String vehicleNumber, Location startLocation) {
        Driver driver = new Driver(id, name, vehicleNumber, startLocation);
        drivers.put(id, driver);
        return driver;
    }

    /** Finds the nearest available driver, assigns the ride, and quotes the fare. */
    public synchronized Ride requestRide(String riderId, Location pickup, Location drop) {
        Driver nearest = findNearestAvailableDriver(pickup)
                .orElseThrow(() -> new IllegalStateException("No drivers available right now"));

        nearest.setAvailable(false);
        Ride ride = new Ride("RIDE-" + rideSequence.getAndIncrement(), riderId, nearest, pickup, drop);
        ride.setFare(fareCalculator.calculate(pickup, drop));
        rides.put(ride.getId(), ride);
        return ride;
    }

    public synchronized void startRide(String rideId) {
        Ride ride = requireRide(rideId);
        transition(ride, RideStatus.REQUESTED, RideStatus.ONGOING);
    }

    public synchronized void completeRide(String rideId) {
        Ride ride = requireRide(rideId);
        transition(ride, RideStatus.ONGOING, RideStatus.COMPLETED);
        ride.getDriver().setCurrentLocation(ride.getDrop());
        ride.getDriver().setAvailable(true);
    }

    public synchronized void cancelRide(String rideId) {
        Ride ride = requireRide(rideId);
        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed ride");
        }
        ride.setStatus(RideStatus.CANCELLED);
        ride.getDriver().setAvailable(true);
    }

    private Optional<Driver> findNearestAvailableDriver(Location pickup) {
        return drivers.values().stream()
                .filter(Driver::isAvailable)
                .min((a, b) -> Double.compare(
                        a.getCurrentLocation().distanceTo(pickup),
                        b.getCurrentLocation().distanceTo(pickup)));
    }

    private void transition(Ride ride, RideStatus expected, RideStatus next) {
        if (ride.getStatus() != expected) {
            throw new IllegalStateException("Ride " + ride.getId() + " must be " + expected + " but is " + ride.getStatus());
        }
        ride.setStatus(next);
    }

    private Ride requireRide(String rideId) {
        Ride ride = rides.get(rideId);
        if (ride == null) throw new IllegalArgumentException("No such ride: " + rideId);
        return ride;
    }

    public List<Driver> availableDrivers() {
        List<Driver> available = new ArrayList<>();
        for (Driver d : drivers.values()) if (d.isAvailable()) available.add(d);
        return available;
    }
}
