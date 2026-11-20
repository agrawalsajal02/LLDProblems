package razorpay.loadbalancer;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinStrategy implements RoutingStrategy {
    private final AtomicInteger cursor = new AtomicInteger(0);

    @Override
    public Server selectServer(List<Server> healthyServers) {
        int index = Math.floorMod(cursor.getAndIncrement(), healthyServers.size());
        return healthyServers.get(index);
    }

    @Override
    public String name() {
        return "round-robin";
    }
}
