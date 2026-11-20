package razorpay.parkinglot;

public class Ticket {
    private final String ticketId;
    private final Vehicle vehicle;
    private final int spotId;
    private final long entryTimeMillis;

    public Ticket(String ticketId, Vehicle vehicle, int spotId, long entryTimeMillis) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.spotId = spotId;
        this.entryTimeMillis = entryTimeMillis;
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getSpotId() {
        return spotId;
    }

    public long getEntryTimeMillis() {
        return entryTimeMillis;
    }
}
