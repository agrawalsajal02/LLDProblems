package companiesProblem.rippling.deliverySystem.refactoredFinal.phase3;

import java.time.LocalDateTime;
import java.util.*;

public class DeliverySystem {
    // driverId se driver details nikalne ke liye map.
    Map<Integer, Driver> driverMap;
    // driverId se us driver ki saari deliveries track karte hain.
    Map<Integer, List<Delivery>> driverDeliveries;
    // analytics fast karne ke liye deliveries ko endTime ke hisaab se sorted rakhte hain.
    NavigableMap<LocalDateTime, List<Delivery>> deliveriesByEndTime;
    // settlement fast karne ke liye deliveries ko settledUpToTime ke hisaab se sorted rakhte hain.
    NavigableMap<LocalDateTime, List<Delivery>> unsettledDeliveriesBySettledTime;
    // total delivery cost store karte hain taaki remaining cost O(1) me mile.
    double totalDeliveryCost;
    // ab tak jitna payment settle ho chuka hai uska running total.
    double settledCost;

    // Sweep line ke liye event: kis time pe driver active/inactive hua.
    private static class Event {
        LocalDateTime time;
        int driverId;
        int type; // +1 for start, -1 for end

        Event(LocalDateTime time, int driverId, int type) {
            this.time = time;
            this.driverId = driverId;
            this.type = type;
        }
    }

    public DeliverySystem() {
        // Saare in-memory indexes initialize kar rahe hain.
        this.driverMap = new HashMap<>();
        this.driverDeliveries = new HashMap<>();
        this.deliveriesByEndTime = new TreeMap<>();
        this.unsettledDeliveriesBySettledTime = new TreeMap<>();
        this.totalDeliveryCost = 0;
        this.settledCost = 0;
    }

    public void addDriver(int driverId, double hourlyRate) {
        // Naya driver add karo aur uski delivery list empty se initialize karo.
        driverMap.put(driverId, new Driver(driverId, hourlyRate));
        driverDeliveries.put(driverId, new ArrayList<>());
    }

    public void addDelivery(int deliveryId, int driverId, LocalDateTime startTime, LocalDateTime endTime) {
        // Delivery add karne se pehle driver exist karta hai ya nahi check karo.
        if (!driverMap.containsKey(driverId)) {
            throw new IllegalArgumentException("Driver does not exist");
        }

        // Delivery object banao aur driver ki delivery list me add karo.
        Delivery delivery = new Delivery(deliveryId, driverId, startTime, endTime);
        driverDeliveries.get(driverId).add(delivery);

        // Phase 3 analytics ke liye endTime index me delivery add karo.
        deliveriesByEndTime.computeIfAbsent(endTime, time -> new ArrayList<>()).add(delivery);

        // Phase 2 settlement ke liye settledUpToTime index me delivery add karo.
        unsettledDeliveriesBySettledTime
                .computeIfAbsent(delivery.settledUpToTime, time -> new ArrayList<>())
                .add(delivery);

        // Total cost precompute kar lo, taaki getCostToBePaid simple subtraction rahe.
        Driver driver = driverMap.get(driverId);
        totalDeliveryCost += delivery.getUnsettledCost(endTime, driver.hourlyRate);
    }

    public double settlePayment(LocalDateTime upToTime) {
        // Is settlement call me jitna pay karna hai woh accumulate karenge.
        double totalToPay = 0;

        // Sirf woh deliveries uthao jinka settledUpToTime upToTime se pehle hai.
        NavigableMap<LocalDateTime, List<Delivery>> readyToSettle =
                unsettledDeliveriesBySettledTime.headMap(upToTime, false);

        // TreeMap view ko modify karne se pehle candidates ko separate list me copy kar lo.
        List<Delivery> candidates = new ArrayList<>();
        for (List<Delivery> deliveries : readyToSettle.values()) {
            candidates.addAll(deliveries);
        }

        // Purane settledUpToTime buckets hata do, kyunki key ab update hone wali hai.
        readyToSettle.clear();

        // Jo deliveries abhi fully settled nahi hui hain unko future ke liye wapas index karenge.
        List<Delivery> stillUnsettled = new ArrayList<>();
        for (Delivery delivery : candidates) {
            // Har delivery ke driver ki hourly rate nikal kar pending cost calculate karo.
            Driver driver = driverMap.get(delivery.driverId);
            totalToPay += delivery.getUnsettledCost(upToTime, driver.hourlyRate);

            // Delivery ko upToTime tak settled mark karo.
            delivery.markSettled(upToTime);

            // Agar delivery ka kuch time abhi bhi unpaid hai, future settlement ke liye rakho.
            if (delivery.hasUnsettledTime()) {
                stillUnsettled.add(delivery);
            }
        }

        // Partially settled deliveries ko naye settledUpToTime key ke under reinsert karo.
        if (!stillUnsettled.isEmpty()) {
            unsettledDeliveriesBySettledTime.computeIfAbsent(upToTime, time -> new ArrayList<>())
                    .addAll(stillUnsettled);
        }

        // Running settled cost update karo aur current payout return karo.
        settledCost += totalToPay;
        return totalToPay;
    }

    public double getCostToBePaid() {
        // Remaining payable = total cost - already settled cost.
        return totalDeliveryCost - settledCost;
    }

    // Phase 3: last 24 hours me max active distinct drivers nikalna hai.
    public int getMaxActiveDriversInTimeWindow(LocalDateTime currentTime) {
        // Last 24 hours ka start time nikal rahe hain.
        LocalDateTime windowStart = currentTime.minusHours(24);

        // Har relevant delivery ke liye start(+1) aur end(-1) event banega.
        List<Event> events = new ArrayList<>();

        // Sirf woh deliveries dekho jinka endTime windowStart ke baad hai.
        for (List<Delivery> deliveries : deliveriesByEndTime.tailMap(windowStart, false).values()) {
            for (Delivery delivery : deliveries) {
                // Agar delivery window se pehle start hui thi, effective start windowStart hoga.
                LocalDateTime start = delivery.startTime.isAfter(windowStart) ? delivery.startTime : windowStart;

                // Agar delivery future me end hoti hai, effective end currentTime hoga.
                LocalDateTime end = delivery.endTime.isBefore(currentTime) ? delivery.endTime : currentTime;

                // start < end ka matlab delivery last 24 hours window me overlap karti hai.
                if (start.isBefore(end)) {
                    // Is time pe driver active count me add hoga.
                    events.add(new Event(start, delivery.driverId, 1));

                    // Is time pe driver active count se remove hoga.
                    events.add(new Event(end, delivery.driverId, -1));
                }
            }
        }

        // Events ko time ke order me sort karo; same time pe end(-1) ko start(+1) se pehle rakho.
        events.sort((a, b) -> {
            int timeComparison = a.time.compareTo(b.time);
            if (timeComparison != 0)
                return timeComparison;
            return Integer.compare(a.type, b.type);
        });

        // maxDistinct final answer hai, activeDrivers currently active distinct drivers ka set hai.
        int maxDistinct = 0;
        Set<Integer> activeDrivers = new HashSet<>();
        // Ek driver ki multiple deliveries overlap kar sakti hain, isliye count map chahiye.
        Map<Integer, Integer> activeDeliveryCount = new HashMap<>();

        for (Event event : events) {
            // Event apply karke driver ki active delivery count update karo.
            int newCount = activeDeliveryCount.getOrDefault(event.driverId, 0) + event.type;
            activeDeliveryCount.put(event.driverId, newCount);

            // Count positive hai toh driver active hai, warna inactive.
            if (newCount > 0)
                activeDrivers.add(event.driverId);
            else
                activeDrivers.remove(event.driverId);

            // Har event ke baad max active distinct drivers update karo.
            maxDistinct = Math.max(maxDistinct, activeDrivers.size());
        }

        // Last 24 hours me peak active distinct drivers return karo.
        return maxDistinct;
    }

    public static void main(String[] args) {
        DeliverySystem system = new DeliverySystem();
        system.addDriver(1, 20.0);
        system.addDriver(2, 30.0);

        LocalDateTime baseTime = LocalDateTime.of(2026, 1, 1, 10, 0);

        // Driver 1 active 100 to 200
        system.addDelivery(101, 1, baseTime.plusMinutes(100), baseTime.plusMinutes(200));
        // Driver 2 active 150 to 250
        system.addDelivery(102, 2, baseTime.plusMinutes(150), baseTime.plusMinutes(250));

        double payout = system.settlePayment(baseTime.plusMinutes(175));
        System.out.println("Payout after 175 minutes: $" + payout);
        System.out.println("Remaining Cost: $" + system.getCostToBePaid());

        System.out.println("Max concurrent drivers in last 24 hours: "
                + system.getMaxActiveDriversInTimeWindow(baseTime.plusMinutes(300)));
        // Expected: 2
    }
}
