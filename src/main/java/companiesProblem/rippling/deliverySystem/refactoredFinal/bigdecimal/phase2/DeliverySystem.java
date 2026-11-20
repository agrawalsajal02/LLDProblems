package companiesProblem.rippling.deliverySystem.refactoredFinal.bigdecimal.phase2;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class DeliverySystem {
    Map<Integer, Driver> driverMap;
    Map<Integer, List<Delivery>> driverDeliveries;
    NavigableMap<LocalDateTime, List<Delivery>> unsettledDeliveriesBySettledTime;
    BigDecimal totalDeliveryCost;
    BigDecimal settledCost;

    public DeliverySystem() {
        this.driverMap = new HashMap<>();
        this.driverDeliveries = new HashMap<>();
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

    public static void main(String[] args) {
        DeliverySystem system = new DeliverySystem();
        system.addDriver(1, new BigDecimal("36.00"));

        LocalDateTime startTime = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime endTime = startTime.plusHours(1);
        system.addDelivery(101, 1, startTime, endTime);

        BigDecimal firstPayout = system.settlePayment(startTime.plusMinutes(30));
        System.out.println("First Payout (after 30 minutes): $" + firstPayout);
        System.out.println("Remaining Cost: $" + system.getCostToBePaid());

        BigDecimal secondPayout = system.settlePayment(startTime.plusHours(2));
        System.out.println("Second Payout (after 2 hours): $" + secondPayout);
        System.out.println("Remaining Cost: $" + system.getCostToBePaid());
    }
}
