package razorpay.loadbalancer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implements the prompt: "Load Balancer — build a REST application acting as a
 * load balancer with dynamic configuration management" (Lead SE, Nov 2025).
 *
 * The "REST app" is represented by {@link #handleRequest}, which is what an HTTP
 * controller would delegate to; "dynamic configuration" is the ability to register/
 * deregister backends and swap routing strategy at runtime, with no restart needed.
 */
public class LoadBalancer {

    private final Map<String, Server> servers = new ConcurrentHashMap<>();
    private volatile RoutingStrategy strategy;

    public LoadBalancer(RoutingStrategy initialStrategy) {
        this.strategy = initialStrategy;
    }

    /** Dynamic config: add a backend without restarting the balancer. */
    public void registerServer(Server server) {
        servers.put(server.getId(), server);
    }

    /** Dynamic config: remove a backend at runtime (e.g. for planned maintenance). */
    public void deregisterServer(String serverId) {
        servers.remove(serverId);
    }

    /** Dynamic config: swap the routing algorithm on the fly. */
    public void updateStrategy(RoutingStrategy newStrategy) {
        this.strategy = newStrategy;
    }

    public void markUnhealthy(String serverId) {
        Server server = requireServer(serverId);
        server.setHealthy(false);
    }

    public void markHealthy(String serverId) {
        Server server = requireServer(serverId);
        server.setHealthy(true);
    }

    /** Equivalent of `POST /route` — picks a backend per the active strategy and "forwards" the request. */
    public String handleRequest(String requestId) {
        List<Server> healthy = healthyServers();
        if (healthy.isEmpty()) {
            throw new IllegalStateException("No healthy backend servers available");
        }
        Server chosen = strategy.selectServer(healthy);
        chosen.incrementConnections();
        try {
            return "request " + requestId + " routed to " + chosen.getId() + " (" + chosen.getHost() + ") via " + strategy.name();
        } finally {
            chosen.decrementConnections();
        }
    }

    private List<Server> healthyServers() {
        List<Server> healthy = new ArrayList<>();
        for (Server s : servers.values()) {
            if (s.isHealthy()) healthy.add(s);
        }
        return healthy;
    }

    private Server requireServer(String id) {
        Server server = servers.get(id);
        if (server == null) throw new IllegalArgumentException("No such server: " + id);
        return server;
    }
}
