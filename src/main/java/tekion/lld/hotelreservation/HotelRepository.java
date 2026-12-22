package tekion.lld.hotelreservation;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory store. A real system would back this with a database. */
public final class HotelRepository {
    private final Map<String, Hotel> hotels = new ConcurrentHashMap<>();

    void save(Hotel hotel) {
        hotels.put(hotel.id(), hotel);
    }

    void delete(String hotelId) {
        hotels.remove(hotelId);
    }

    Hotel get(String hotelId) {
        Hotel hotel = hotels.get(hotelId);
        if (hotel == null) {
            throw new NoSuchElementException("Hotel not found: " + hotelId);
        }
        return hotel;
    }

    List<Hotel> findByLocation(String location) {
        return hotels.values().stream()
            .filter(hotel -> hotel.location().equalsIgnoreCase(location))
            .toList();
    }
}
