package tekion.lld.hotelreservation;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

public final class Hotel {
    private final String id;
    private final String name;
    private final String location;
    private final Map<String, RoomType> roomTypes = new ConcurrentHashMap<>();

    Hotel(String id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    void addRoomType(RoomType roomType) {
        roomTypes.put(roomType.id(), roomType);
    }

    void removeRoomType(String roomTypeId) {
        // Stop selling as well: a booking in progress may already hold a reference to this room type.
        roomType(roomTypeId).stopSelling();
        roomTypes.remove(roomTypeId);
    }

    RoomType roomType(String roomTypeId) {
        RoomType roomType = roomTypes.get(roomTypeId);
        if (roomType == null) {
            throw new NoSuchElementException("Room type not found: " + roomTypeId);
        }
        return roomType;
    }

    Collection<RoomType> roomTypes() {
        return List.copyOf(roomTypes.values());
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String location() {
        return location;
    }
}
