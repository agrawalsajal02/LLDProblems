package razorpay.pubsubqueue;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Broker: owns topics, exposes publish/subscribe/poll/commit. */
public class PubSubBroker {
    private final Map<String, Topic> topics = new ConcurrentHashMap<>();

    public Topic createTopic(String name) {
        return topics.computeIfAbsent(name, Topic::new);
    }

    public Message publish(String topicName, String payload) {
        return getTopic(topicName).publish(payload);
    }

    public void subscribe(String topicName, String subscriberId) {
        getTopic(topicName).subscribe(subscriberId);
    }

    public List<Message> poll(String topicName, String subscriberId, int maxMessages) {
        return getTopic(topicName).poll(subscriberId, maxMessages);
    }

    public void commit(String topicName, String subscriberId, long upToOffsetInclusive) {
        getTopic(topicName).commit(subscriberId, upToOffsetInclusive);
    }

    private Topic getTopic(String name) {
        Topic topic = topics.get(name);
        if (topic == null) {
            throw new IllegalArgumentException("No such topic: " + name);
        }
        return topic;
    }
}
