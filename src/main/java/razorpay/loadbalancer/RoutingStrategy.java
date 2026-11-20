package razorpay.loadbalancer;

import java.util.List;

/** Strategy interface — lets the balancer's routing algorithm be swapped at runtime via config. */
public interface RoutingStrategy {
    Server selectServer(List<Server> healthyServers);

    String name();
}
