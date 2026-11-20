package companiesProblem.rippling.deliverySystem.refactoredFinal.bigdecimal.phase1;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class DeliverySystem {
    Map<Integer, Driver> driverMap;
    Map<Integer, Delivery> deliveryMap;

    public DeliverySystem() {
        this.driverMap = new HashMap<>();
        this.deliveryMap = new HashMap<>();
    }

    public void addDriver(int driverId, BigDecimal hourlyRate) {
        driverMap.put(driverId, new Driver(driverId, hourlyRate));
    }

    public void addDelivery(int deliveryId, int driverId, LocalDateTime startTime, LocalDateTime endTime) {
        if (!driverMap.containsKey(driverId)) {
            throw new IllegalArgumentException("Driver does not exist");
        }
        deliveryMap.put(deliveryId, new Delivery(deliveryId, driverId, startTime, endTime));
    }

    public BigDecimal calculateDeliveryCost(int deliveryId) {
        Delivery delivery = deliveryMap.get(deliveryId);
        if (delivery == null) {
            return BigDecimal.ZERO.setScale(2);
        }

        Driver driver = driverMap.get(delivery.driverId);
        return delivery.calculateCost(driver.hourlyRate);
    }

    public static void main(String[] args) {
        DeliverySystem system = new DeliverySystem();
        system.addDriver(1, new BigDecimal("20.70"));

        LocalDateTime startTime = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime endTime = LocalDateTime.of(2026, 1, 1, 10, 7);
        system.addDelivery(101, 1, startTime, endTime);

        System.out.println("Cost for Delivery 101: $" + system.calculateDeliveryCost(101));
    }
}
