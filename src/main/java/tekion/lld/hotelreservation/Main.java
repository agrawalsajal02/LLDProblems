package tekion.lld.hotelreservation;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class Main {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);
    private static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    private final HotelRepository hotels = new HotelRepository();
    private final InAppChannel inApp = new InAppChannel();
    // Runnable::run sends inline to keep the demo output in order. Production passes a thread pool.
    private final NotificationService notifications =
        new NotificationService(List.of(inApp, new EmailChannel(), new PushChannel()), Runnable::run);
    private final HotelAdminService admin = new HotelAdminService(hotels, CLOCK);
    private final SearchService search = new SearchService(hotels);
    private final ReservationService reservations = new ReservationService(hotels, notifications, CLOCK);

    private final String hotel = admin.addHotel("Taj", "Goa");
    private final String deluxe = admin.addRoomType(hotel, "Deluxe", 2, 5000, 2);
    private final String suite = admin.addRoomType(hotel, "Suite", 3, 12000, 1);

    public static void main(String[] args) throws Exception {
        new Main().searchFilters();
        new Main().bookingAndRetry();
        new Main().cancelAndHistory();
        new Main().adminChanges();
        new Main().concurrentBookings();
        new Main().notificationFailure();
        System.out.println("\nAll checks passed");
    }

    private void searchFilters() {
        System.out.println("Search");
        admin.addRoomType(admin.addHotel("Oberoi", "Mumbai"), "Deluxe", 2, 4000, 5);
        check("Goa, cheapest first", List.of(deluxe, suite), find(SearchCriteria.in("goa", stay(10, 12))));
        check("3+ beds", List.of(suite), find(SearchCriteria.in("Goa", stay(10, 12)).minBeds(3)));
        check("price 1000..6000", List.of(deluxe),
            find(SearchCriteria.in("Goa", stay(10, 12)).pricePerNightBetween(1000, 6000)));
        check("2 rooms", List.of(deluxe), find(SearchCriteria.in("Goa", stay(10, 12)).rooms(2)));
    }

    private void bookingAndRetry() {
        System.out.println("\nBooking");
        BookingRequest request = request("k1", "asha", suite, stay(10, 13));
        Reservation first = reservations.book(request);
        check("price for 3 nights", 36000L, first.totalPrice());
        check("retry returns the same reservation", first, reservations.book(request));
        check("only one confirmation", 1, inApp.inbox("asha").size());
        checkThrows("key reused for other dates", IllegalArgumentException.class,
            () -> reservations.book(request("k1", "asha", suite, stay(20, 21))));
        checkThrows("overlapping stay", RoomUnavailableException.class,
            () -> reservations.book(request("k2", "ravi", suite, stay(12, 14))));
        check("failed booking consumed no night", List.of(deluxe, suite),
            find(SearchCriteria.in("Goa", stay(13, 14))));
        Reservation backToBack = reservations.book(request("k2", "ravi", suite, stay(13, 14)));
        check("check-in on another guest's check-out day", ReservationStatus.CONFIRMED, backToBack.status());
        checkThrows("check-in in the past", IllegalArgumentException.class, () -> reservations.book(
            request("k3", "ravi", suite, new StayPeriod(TODAY.minusDays(1), TODAY.plusDays(1)))));
    }

    private void cancelAndHistory() {
        System.out.println("\nCancel and history");
        Reservation early = reservations.book(request("k1", "asha", suite, stay(10, 12)));
        Reservation late = reservations.book(request("k2", "asha", deluxe, stay(20, 21)));
        checkThrows("another guest cannot cancel", NoSuchElementException.class,
            () -> reservations.cancel(early.id(), "ravi"));
        reservations.cancel(early.id(), "asha");
        reservations.cancel(early.id(), "asha");
        check("2 confirmations + 1 cancellation", 3, inApp.inbox("asha").size());
        check("room is back on sale", List.of(suite), find(SearchCriteria.in("Goa", stay(10, 12)).minBeds(3)));
        check("history, latest first", List.of(late, early), reservations.history("asha"));

        Reservation today = reservations.book(request("k3", "asha", deluxe, stay(1, 2)));
        checkThrows("cancel on check-in day", IllegalStateException.class,
            () -> reservations.cancel(today.id(), "asha"));
    }

    private void adminChanges() {
        System.out.println("\nAdmin changes");
        Reservation booked = reservations.book(request("k1", "asha", deluxe, stay(10, 11)));
        admin.updatePrice(hotel, deluxe, 9000);
        check("old booking keeps its price", 5000L, booked.totalPrice());
        check("new booking pays the new price", 9000L,
            reservations.book(request("k2", "asha", deluxe, stay(10, 11))).totalPrice());
        checkThrows("inventory below booked rooms", IllegalArgumentException.class,
            () -> admin.updateInventory(hotel, deluxe, 1));
        admin.updateInventory(hotel, deluxe, 3);
        admin.removeRoomType(hotel, suite);
        check("removed room type is not found", List.of(deluxe), find(SearchCriteria.in("Goa", stay(10, 11))));
        admin.removeHotel(hotel);
        check("removed hotel is not found", List.of(), find(SearchCriteria.in("Goa", stay(10, 11))));
        check("history survives removal", 2, reservations.history("asha").size());
        check("and can still be cancelled", ReservationStatus.CANCELLED,
            reservations.cancel(booked.id(), "asha").status());
    }

    private void concurrentBookings() throws Exception {
        System.out.println("\n50 guests race for 2 rooms, each request sent twice");
        notifications.setPreferences("guest", Set.of());
        ExecutorService pool = Executors.newFixedThreadPool(16);
        List<Callable<String>> attempts = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            BookingRequest request = request("k" + i / 2, "guest", deluxe, stay(10, 12));
            attempts.add(() -> {
                try {
                    return reservations.book(request).id();
                } catch (RoomUnavailableException e) {
                    return "SOLD_OUT";
                }
            });
        }
        int succeeded = 0;
        for (Future<String> result : pool.invokeAll(attempts)) {
            succeeded += result.get().equals("SOLD_OUT") ? 0 : 1;
        }
        pool.shutdown();
        check("reservations created", 2, reservations.history("guest").size());
        check("successful responses, retries included", 4, succeeded);
    }

    private void notificationFailure() {
        System.out.println("\nBroken email provider");
        NotificationChannel brokenEmail = new NotificationChannel() {
            @Override
            public ChannelType type() {
                return ChannelType.EMAIL;
            }

            @Override
            public void send(String guestId, String message) {
                throw new IllegalStateException("email provider is down");
            }
        };
        ReservationService service = new ReservationService(
            hotels, new NotificationService(List.of(brokenEmail, inApp), Runnable::run), CLOCK);
        check("booking still succeeds", ReservationStatus.CONFIRMED,
            service.book(request("k1", "asha", suite, stay(10, 11))).status());
        check("in-app still delivered", 1, inApp.inbox("asha").size());
    }

    private BookingRequest request(String key, String guest, String roomType, StayPeriod stay) {
        return new BookingRequest(key, guest, hotel, roomType, stay, 1);
    }

    private List<String> find(SearchCriteria.Builder criteria) {
        return search.search(criteria.build()).stream().map(SearchResult::roomTypeId).toList();
    }

    private static StayPeriod stay(int checkInDay, int checkOutDay) {
        return new StayPeriod(TODAY.withDayOfMonth(checkInDay), TODAY.withDayOfMonth(checkOutDay));
    }

    private static void check(String label, Object expected, Object actual) {
        System.out.println(label + " -> " + actual);
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": expected " + expected + " but got " + actual);
        }
    }

    private static void checkThrows(String label, Class<? extends Exception> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (expected.isInstance(e)) {
                System.out.println(label + " -> rejected: " + e.getMessage());
                return;
            }
            throw e;
        }
        throw new AssertionError(label + ": expected " + expected.getSimpleName());
    }
}
