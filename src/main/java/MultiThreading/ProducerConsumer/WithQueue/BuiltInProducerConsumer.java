package MultiThreading.ProducerConsumer.WithQueue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class BuiltInProducerConsumer {
    public static void main(String[] args) {
        // Shared queue with a fixed capacity of 10
        BlockingQueue<Item> queue = new ArrayBlockingQueue<>(10);

        // Producer Runnable
        Runnable producer = () -> {
            while (true) {
                try {
                    Item item = generateItem();
                    queue.put(item); // Blocks automatically if the queue is full
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };

        // Consumer Runnable
        Runnable consumer = () -> {
            while (true) {
                try {
                    Item item = queue.take(); // Blocks automatically if the queue is empty
                    processItem(item);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };

        // Start Producer and Consumer Threads
        new Thread(producer).start();
        new Thread(producer).start();
        new Thread(consumer).start();
        new Thread(consumer).start();
    }

    private static Item generateItem() { return new Item(); }
    private static void processItem(Item item) { }
    static class Item {}
}