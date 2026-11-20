package razorpay.loadbalancer;

import java.util.Comparator;
import java.util.List;

/** Routes to whichever healthy server currently has the fewest active connections. */
public class LeastConnectionsStrategy implements RoutingStrategy {
    @Override
    public Server selectServer(List<Server> healthyServers) {
        return healthyServers.stream()
                .min(Comparator.comparingInt(Server::getActiveConnections))
                .orElseThrow();
    }

    @Override
    public String name() {
        return "least-connections";
    }
}
