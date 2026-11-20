package razorpay.parkinglot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Singleton: there is exactly one parking lot in the system. */
public class ParkingLot {

    private static volatile ParkingLot instance;

    private final List<ParkingSpot> spots = new ArrayList<>();
    private final Map<String, Ticket> activeTickets = new HashMap<>();
    private final FeeCalculator feeCalculator = new FeeCalculator();
    private final AtomicInteger ticketSequence = new AtomicInteger(1);

    private ParkingLot() {
    }

    public static ParkingLot getInstance() {
        if (instance == null) {
            synchronized (ParkingLot.class) {
                if (instance == null) {
                    instance = new ParkingLot();
                }
            }
        }
        return instance;
    }

    public synchronized void addSpot(ParkingSpot spot) {
        spots.add(spot);
    }

    /** Parks the vehicle in the first free compatible spot and issues a ticket. */
    public synchronized Ticket park(Vehicle vehicle) {
        for (ParkingSpot spot : spots) {
            if (spot.canFit(vehicle)) {
                spot.park(vehicle);
                String ticketId = "T-" + ticketSequence.getAndIncrement();
                Ticket ticket = new Ticket(ticketId, vehicle, spot.getSpotId(), System.currentTimeMillis());
                activeTickets.put(ticketId, ticket);
                return ticket;
            }
        }
        throw new IllegalStateException("No free spot available for " + vehicle.getType());
    }

    /** Vacates the spot tied to the ticket and returns the fee due. */
    public synchronized double unpark(String ticketId) {
        Ticket ticket = activeTickets.remove(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Unknown or already-closed ticket: " + ticketId);
        }
        spots.stream()
                .filter(s -> s.getSpotId() == ticket.getSpotId())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Spot not found for ticket " + ticketId))
                .vacate();
        return feeCalculator.calculateFee(ticket, System.currentTimeMillis());
    }

    public synchronized long availableSpots(VehicleType type) {
        return spots.stream().filter(s -> s.getSupportedType() == type && s.isFree()).count();
    }

    public synchronized List<ParkingSpot> getSpots() {
        return new ArrayList<>(spots);
    }
}
