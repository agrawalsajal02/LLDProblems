package razorpay.loadbalancer;

public class Server {
    private final String id;
    private final String host;
    private boolean healthy = true;
    private int activeConnections = 0;

    public Server(String id, String host) {
        this.id = id;
        this.host = host;
    }

    public String getId() {
        return id;
    }

    public String getHost() {
        return host;
    }

    public boolean isHealthy() {
        return healthy;
    }

    public void setHealthy(boolean healthy) {
        this.healthy = healthy;
    }

    public int getActiveConnections() {
        return activeConnections;
    }

    public void incrementConnections() {
        activeConnections++;
    }

    public void decrementConnections() {
        activeConnections = Math.max(0, activeConnections - 1);
    }

    @Override
    public String toString() {
        return id + "@" + host + (healthy ? "" : "[DOWN]") + " (active=" + activeConnections + ")";
    }
}
