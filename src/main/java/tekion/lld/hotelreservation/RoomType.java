package tekion.lld.hotelreservation;

import java.time.LocalDate;
import java.util.TreeMap;

/**
 * Owns price and inventory of one room type. All state is guarded by this object's lock,
 * so bookings of different room types never block each other.
 */
public final class RoomType {
    private final String id;
    private final String name;
    private final int beds;
    private final TreeMap<LocalDate, Integer> bookedByNight = new TreeMap<>();
    private long pricePerNight;
    private int totalRooms;
    private boolean onSale = true;

    RoomType(String id, String name, int beds, long pricePerNight, int totalRooms) {
        if (beds <= 0) {
            throw new IllegalArgumentException("beds must be positive: " + beds);
        }
        this.id = id;
        this.name = name;
        this.beds = beds;
        updatePrice(pricePerNight);
        updateTotalRooms(totalRooms, LocalDate.MIN);
    }

    /** Books every night or none. Returns the total price, read under the same lock as the inventory. */
    synchronized long reserve(StayPeriod stay, int rooms) {
        if (availableRooms(stay) < rooms) {
            throw new RoomUnavailableException(name + " is not available for " + stay);
        }
        for (LocalDate night : stay.nights()) {
            bookedByNight.merge(night, rooms, Integer::sum);
        }
        return totalPrice(stay, rooms);
    }

    synchronized void release(StayPeriod stay, int rooms) {
        for (LocalDate night : stay.nights()) {
            bookedByNight.merge(night, -rooms, Integer::sum);
        }
    }

    /** A stay is limited by its busiest night. */
    synchronized int availableRooms(StayPeriod stay) {
        if (!onSale) {
            return 0;
        }
        int maxBooked = 0;
        for (LocalDate night : stay.nights()) {
            maxBooked = Math.max(maxBooked, bookedByNight.getOrDefault(night, 0));
        }
        return totalRooms - maxBooked;
    }

    synchronized long totalPrice(StayPeriod stay, int rooms) {
        return pricePerNight * stay.nights().size() * rooms;
    }

    synchronized void updatePrice(long pricePerNight) {
        if (pricePerNight <= 0) {
            throw new IllegalArgumentException("Price must be positive: " + pricePerNight);
        }
        this.pricePerNight = pricePerNight;
    }

    /** Rejects a reduction that would leave an existing booking from today onwards without a room. */
    synchronized void updateTotalRooms(int totalRooms, LocalDate today) {
        int maxBooked = bookedByNight.tailMap(today).values().stream().mapToInt(Integer::intValue).max().orElse(0);
        if (totalRooms < maxBooked) {
            throw new IllegalArgumentException(maxBooked + " rooms are already booked, cannot reduce to " + totalRooms);
        }
        this.totalRooms = totalRooms;
    }

    /** No new bookings. Existing reservations stay valid. */
    synchronized void stopSelling() {
        onSale = false;
    }

    public synchronized long pricePerNight() {
        return pricePerNight;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int beds() {
        return beds;
    }
}
