package razorpay.pubsubqueue;

import java.util.List;

/**
 * Demo for: "Persistent Pub/Sub Queue — guaranteed delivery, ordered messages" (SDE-2, Apr 2025).
 * Two subscribers consume the same topic at different paces; both eventually see
 * every message, strictly in publish order — nothing is lost or reordered.
 */
public class PubSubDemo {
    public static void main(String[] args) {
        PubSubBroker broker = new PubSubBroker();
        broker.createTopic("payments.captured");

        broker.publish("payments.captured", "txn-1 captured Rs.500");
        broker.publish("payments.captured", "txn-2 captured Rs.1200");

        broker.subscribe("payments.captured", "ledger-service");
        broker.subscribe("payments.captured", "notification-service");

        // ledger-service polls and commits immediately.
        List<Message> ledgerBatch = broker.poll("payments.captured", "ledger-service", 10);
        System.out.println("ledger-service received: " + ledgerBatch);
        broker.commit("payments.captured", "ledger-service", ledgerBatch.get(ledgerBatch.size() - 1).getOffset());

        // A third message arrives before notification-service has even polled once.
        broker.publish("payments.captured", "txn-3 captured Rs.75");

        // notification-service is "slow" — it now polls and must see ALL THREE, in order.
        List<Message> notifBatch = broker.poll("payments.captured", "notification-service", 10);
        System.out.println("notification-service received (slow poller, sees all 3 in order): " + notifBatch);

        // ledger-service polls again — guaranteed to only get what it hasn't acked yet.
        List<Message> ledgerBatch2 = broker.poll("payments.captured", "ledger-service", 10);
        System.out.println("ledger-service second poll (only the new message): " + ledgerBatch2);

        System.out.println("Durable log size on topic: " + broker.publish("payments.captured", "txn-4 (probe)").getOffset());
    }
}
