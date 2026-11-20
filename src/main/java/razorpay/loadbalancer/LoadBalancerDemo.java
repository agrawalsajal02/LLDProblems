package razorpay.loadbalancer;

/** Demo for: "Load Balancer — REST app, dynamic configuration management" (Lead SE, Nov 2025). */
public class LoadBalancerDemo {
    public static void main(String[] args) {
        LoadBalancer lb = new LoadBalancer(new RoundRobinStrategy());
        lb.registerServer(new Server("srv-1", "10.0.0.1:8080"));
        lb.registerServer(new Server("srv-2", "10.0.0.2:8080"));
        lb.registerServer(new Server("srv-3", "10.0.0.3:8080"));

        System.out.println("-- round robin --");
        for (int i = 1; i <= 5; i++) {
            System.out.println("  " + lb.handleRequest("req-" + i));
        }

        System.out.println("\n-- dynamic config: take srv-2 out of rotation at runtime --");
        lb.markUnhealthy("srv-2");
        for (int i = 6; i <= 8; i++) {
            System.out.println("  " + lb.handleRequest("req-" + i));
        }

        System.out.println("\n-- dynamic config: swap strategy to least-connections --");
        lb.markHealthy("srv-2");
        lb.updateStrategy(new LeastConnectionsStrategy());
        for (int i = 9; i <= 11; i++) {
            System.out.println("  " + lb.handleRequest("req-" + i));
        }

        System.out.println("\n-- dynamic config: deregister srv-3 entirely --");
        lb.deregisterServer("srv-3");
        System.out.println("  " + lb.handleRequest("req-12"));
    }
}
