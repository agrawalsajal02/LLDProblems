package tekion.lld.hotelreservation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Read path. A result is only a hint: the room can be sold before the guest books it,
 * and the booking path checks inventory again.
 */
public final class SearchService {
    private final HotelRepository hotels;

    public SearchService(HotelRepository hotels) {
        this.hotels = hotels;
    }

    /** Cheapest first. */
    public List<SearchResult> search(SearchCriteria criteria) {
        List<SearchResult> results = new ArrayList<>();
        for (Hotel hotel : hotels.findByLocation(criteria.location())) {
            for (RoomType roomType : hotel.roomTypes()) {
                long price = roomType.pricePerNight();
                if (!criteria.matches(roomType.beds(), price)) {
                    continue;
                }
                int available = roomType.availableRooms(criteria.stay());
                if (available >= criteria.rooms()) {
                    results.add(new SearchResult(hotel.id(), hotel.name(), roomType.id(),
                        roomType.name(), roomType.beds(), price, available));
                }
            }
        }
        results.sort(Comparator.comparingLong(SearchResult::pricePerNight));
        return results;
    }
}
