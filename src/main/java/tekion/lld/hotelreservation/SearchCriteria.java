package tekion.lld.hotelreservation;

/** Location and dates are required; everything else is optional. */
public final class SearchCriteria {
    private final String location;
    private final StayPeriod stay;
    private final int rooms;
    private final int minBeds;
    private final long minPrice;
    private final long maxPrice;

    private SearchCriteria(Builder builder) {
        this.location = builder.location;
        this.stay = builder.stay;
        this.rooms = builder.rooms;
        this.minBeds = builder.minBeds;
        this.minPrice = builder.minPrice;
        this.maxPrice = builder.maxPrice;
    }

    public static Builder in(String location, StayPeriod stay) {
        return new Builder(location, stay);
    }

    String location() {
        return location;
    }

    StayPeriod stay() {
        return stay;
    }

    int rooms() {
        return rooms;
    }

    boolean matches(int beds, long pricePerNight) {
        return beds >= minBeds && pricePerNight >= minPrice && pricePerNight <= maxPrice;
    }

    public static final class Builder {
        private final String location;
        private final StayPeriod stay;
        private int rooms = 1;
        private int minBeds = 1;
        private long minPrice = 0;
        private long maxPrice = Long.MAX_VALUE;

        private Builder(String location, StayPeriod stay) {
            this.location = location;
            this.stay = stay;
        }

        public Builder rooms(int rooms) {
            this.rooms = rooms;
            return this;
        }

        public Builder minBeds(int minBeds) {
            this.minBeds = minBeds;
            return this;
        }

        public Builder pricePerNightBetween(long minPrice, long maxPrice) {
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            return this;
        }

        public SearchCriteria build() {
            if (rooms <= 0 || minPrice > maxPrice) {
                throw new IllegalArgumentException("Invalid search: rooms=" + rooms
                    + ", price=" + minPrice + ".." + maxPrice);
            }
            return new SearchCriteria(this);
        }
    }
}
