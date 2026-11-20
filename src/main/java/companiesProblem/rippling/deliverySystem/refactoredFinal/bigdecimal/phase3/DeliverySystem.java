package companiesProblem.rippling.deliverySystem.refactoredFinal.bigdecimal.phase3;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;

public class DeliverySystem {
    Map<Integer, Driver> driverMap;
    Map<Integer, List<Delivery>> driverDeliveries;
    NavigableMap<LocalDateTime, List<Delivery>> deliveriesByEndTime;
    NavigableMap<LocalDateTime, List<Delivery>> unsettledDeliveriesBySettledTime;
    BigDecimal totalDeliveryCost;
    BigDecimal settledCost;

    private static class Event {
        LocalDateTime time;
        int driverId;
        int type;

        Event(LocalDateTime time, int driverId, int type) {
            this.time = time;
            this.driverId = driverId;
            this.type = type;
        }
    }

    public DeliverySystem() {
        this.driverMap = new HashMap<>();
        this.driverDeliveries = new HashMap<>();
        this.deliveriesByEndTime = new TreeMap<>();
        this.unsettledDeliveriesBySettledTime = new TreeMap<>();
        this.totalDeliveryCost = BigDecimal.ZERO.setScale(2);
        this.settledCost = BigDecimal.ZERO.setScale(2);
    }

    public void addDriver(int driverId, BigDecimal hourlyRate) {
        driverMap.put(driverId, new Driver(driverId, hourlyRate));
        driverDeliveries.put(driverId, new ArrayList<>());
    }

    public void addDelivery(int deliveryId, int driverId, LocalDateTime startTime, LocalDateTime endTime) {
        if (!driverMap.containsKey(driverId)) {
            throw new IllegalArgumentException("Driver does not exist");
        }
        Delivery delivery = new Delivery(deliveryId, driverId, startTime, endTime);
        driverDeliveries.get(driverId).add(delivery);
        deliveriesByEndTime.computeIfAbsent(endTime, time -> new ArrayList<>()).add(delivery);
        unsettledDeliveriesBySettledTime
                .computeIfAbsent(delivery.settledUpToTime, time -> new ArrayList<>())
                .add(delivery);

        Driver driver = driverMap.get(driverId);
        totalDeliveryCost = totalDeliveryCost.add(delivery.getUnsettledCost(endTime, driver.hourlyRate));
    }

    public BigDecimal settlePayment(LocalDateTime upToTime) {
        BigDecimal totalToPay = BigDecimal.ZERO.setScale(2);
        NavigableMap<LocalDateTime, List<Delivery>> readyToSettle =
                unsettledDeliveriesBySettledTime.headMap(upToTime, false);

        List<Delivery> candidates = new ArrayList<>();
        for (List<Delivery> deliveries : readyToSettle.values()) {
            candidates.addAll(deliveries);
        }

        readyToSettle.clear();

        List<Delivery> stillUnsettled = new ArrayList<>();
        for (Delivery delivery : candidates) {
            Driver driver = driverMap.get(delivery.driverId);
            totalToPay = totalToPay.add(delivery.getUnsettledCost(upToTime, driver.hourlyRate));
            delivery.markSettled(upToTime);
            if (delivery.hasUnsettledTime()) {
                stillUnsettled.add(delivery);
            }
        }

        if (!stillUnsettled.isEmpty()) {
            unsettledDeliveriesBySettledTime.computeIfAbsent(upToTime, time -> new ArrayList<>())
                    .addAll(stillUnsettled);
        }

        settledCost = settledCost.add(totalToPay);
        return totalToPay;
    }

    public BigDecimal getCostToBePaid() {
        return totalDeliveryCost.subtract(settledCost);
    }

    public int getMaxActiveDriversInTimeWindow(LocalDateTime currentTime) {
        // Last 24 hours window starts from currentTime - 24 hours.
        LocalDateTime windowStart = currentTime.minusHours(24);

        // Each delivery contributes two events: +1 when driver becomes active, -1 when inactive.
        List<Event> events = new ArrayList<>();

        // Only check deliveries whose end time is after the window start.
        for (List<Delivery> deliveries : deliveriesByEndTime.tailMap(windowStart, false).values()) {
            for (Delivery delivery : deliveries) {
                // Clip delivery start to the window start if delivery began before last 24 hours.
                LocalDateTime start = delivery.startTime.isAfter(windowStart) ? delivery.startTime : windowStart;

                // Clip delivery end to current time if delivery ends in the future.
                LocalDateTime end = delivery.endTime.isBefore(currentTime) ? delivery.endTime : currentTime;

                // If clipped start is before clipped end, delivery overlaps with last 24 hours.
                if (start.isBefore(end)) {
                    // Driver becomes active at this effective start time.
                    events.add(new Event(start, delivery.driverId, 1));

                    // Driver becomes inactive at this effective end time.
                    events.add(new Event(end, delivery.driverId, -1));
                }
            }
        }

        events.sort((a, b) -> {
            int timeComparison = a.time.compareTo(b.time);
            if (timeComparison != 0) {
                return timeComparison;
            }
            return Integer.compare(a.type, b.type);
        });

        int maxDistinct = 0;
        Set<Integer> activeDrivers = new HashSet<>();
        Map<Integer, Integer> activeDeliveryCount = new HashMap<>();

        for (Event event : events) {
            int newCount = activeDeliveryCount.getOrDefault(event.driverId, 0) + event.type;
            activeDeliveryCount.put(event.driverId, newCount);

            if (newCount > 0) {
                activeDrivers.add(event.driverId);
            } else {
                activeDrivers.remove(event.driverId);
            }

            maxDistinct = Math.max(maxDistinct, activeDrivers.size());
        }

        return maxDistinct;
    }

    public static void main(String[] args) {
        DeliverySystem system = new DeliverySystem();
        system.addDriver(1, new BigDecimal("20.00"));
        system.addDriver(2, new BigDecimal("30.00"));

        LocalDateTime baseTime = LocalDateTime.of(2026, 1, 1, 10, 0);

        system.addDelivery(101, 1, baseTime.plusMinutes(100), baseTime.plusMinutes(200));
        system.addDelivery(102, 2, baseTime.plusMinutes(150), baseTime.plusMinutes(250));

        BigDecimal payout = system.settlePayment(baseTime.plusMinutes(175));
        System.out.println("Payout after 175 minutes: $" + payout);
        System.out.println("Remaining Cost: $" + system.getCostToBePaid());

        System.out.println("Max concurrent drivers in last 24 hours: "
                + system.getMaxActiveDriversInTimeWindow(baseTime.plusMinutes(300)));
    }
}
