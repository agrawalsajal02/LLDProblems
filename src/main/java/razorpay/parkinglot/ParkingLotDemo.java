package razorpay.parkinglot;

/**
 * Demo for: "Vehicle Parking System — Sedan/Compact types, fee calculation,
 * implemented with Factory and Singleton patterns" (Product Dev Engineer-1, Mar 2025).
 */
public class ParkingLotDemo {
    public static void main(String[] args) throws InterruptedException {
        ParkingLot lot = ParkingLot.getInstance();
        lot.addSpot(new ParkingSpot(1, VehicleType.COMPACT));
        lot.addSpot(new ParkingSpot(2, VehicleType.COMPACT));
        lot.addSpot(new ParkingSpot(3, VehicleType.SEDAN));

        Vehicle car1 = VehicleFactory.create(VehicleType.COMPACT, "KA-01-1234");
        Vehicle car2 = VehicleFactory.create(VehicleType.SEDAN, "KA-02-5678");

        Ticket t1 = lot.park(car1);
        Ticket t2 = lot.park(car2);
        System.out.println("Issued ticket " + t1.getTicketId() + " for " + car1 + " at spot " + t1.getSpotId());
        System.out.println("Issued ticket " + t2.getTicketId() + " for " + car2 + " at spot " + t2.getSpotId());
        System.out.println("Free compact spots: " + lot.availableSpots(VehicleType.COMPACT));

        Thread.sleep(50); // simulate time spent parked

        double fee1 = lot.unpark(t1.getTicketId());
        System.out.printf("Fee for %s on exit: Rs. %.2f%n", car1, fee1);
        System.out.println("Free compact spots after exit: " + lot.availableSpots(VehicleType.COMPACT));

        System.out.println("Singleton check -> same instance: " + (lot == ParkingLot.getInstance()));
    }
}
