package razorpay.cabbooking;

/** Demo for: "Cab booking service like Ola/Uber" (SSE machine-coding round, Nov 2024). */
public class CabBookingDemo {
    public static void main(String[] args) {
        CabBookingService service = new CabBookingService();

        service.registerDriver("d1", "Ramesh", "KA-01-AA-1111", new Location(12.935, 77.610));
        service.registerDriver("d2", "Suresh", "KA-01-BB-2222", new Location(12.972, 77.594));

        Location pickup = new Location(12.934, 77.611);
        Location drop = new Location(12.976, 77.603);

        Ride ride = service.requestRide("rider-alice", pickup, drop);
        System.out.println("Matched nearest driver -> " + ride);
        System.out.println("Available drivers right after match: " + service.availableDrivers());

        service.startRide(ride.getId());
        System.out.println("Ride started -> status=" + ride.getStatus());

        service.completeRide(ride.getId());
        System.out.println("Ride completed -> " + ride);
        System.out.println("Driver back to available pool: " + service.availableDrivers());

        try {
            service.startRide(ride.getId()); // already completed -> illegal transition
        } catch (IllegalStateException e) {
            System.out.println("Expected guard triggered: " + e.getMessage());
        }
    }
}
