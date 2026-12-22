package tekion.lld.hotelreservation;

import java.time.Clock;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

/** Used by hotel managers: hotels, room types, price and inventory. */
public final class HotelAdminService {
    private final HotelRepository hotels;
    private final Clock clock;
    private final AtomicLong nextId = new AtomicLong(1);

    public HotelAdminService(HotelRepository hotels, Clock clock) {
        this.hotels = hotels;
        this.clock = clock;
    }

    public String addHotel(String name, String location) {
        Hotel hotel = new Hotel("H" + nextId.getAndIncrement(), name, location);
        hotels.save(hotel);
        return hotel.id();
    }

    public void removeHotel(String hotelId) {
        Hotel hotel = hotels.get(hotelId);
        hotels.delete(hotelId);
        hotel.roomTypes().forEach(RoomType::stopSelling);
    }

    public String addRoomType(String hotelId, String name, int beds, long pricePerNight, int totalRooms) {
        RoomType roomType = new RoomType("R" + nextId.getAndIncrement(), name, beds, pricePerNight, totalRooms);
        hotels.get(hotelId).addRoomType(roomType);
        return roomType.id();
    }

    public void removeRoomType(String hotelId, String roomTypeId) {
        hotels.get(hotelId).removeRoomType(roomTypeId);
    }

    /** Applies to new bookings only: a reservation keeps the price it was booked at. */
    public void updatePrice(String hotelId, String roomTypeId, long pricePerNight) {
        hotels.get(hotelId).roomType(roomTypeId).updatePrice(pricePerNight);
    }

    public void updateInventory(String hotelId, String roomTypeId, int totalRooms) {
        hotels.get(hotelId).roomType(roomTypeId).updateTotalRooms(totalRooms, LocalDate.now(clock));
    }
}
