package tekion.lld.hotelreservation;

public record SearchResult(
    String hotelId,
    String hotelName,
    String roomTypeId,
    String roomTypeName,
    int beds,
    long pricePerNight,
    int availableRooms
) {
}
