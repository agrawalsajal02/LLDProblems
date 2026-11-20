package MultiThreading.ProducerConsumer.WithQueue;


import java.util.concurrent.*;

// 1. THE SHARED BUFFER (Your class)
public class SharedBuffer<E> {
    private final BlockingQueue<E> queue;

    public SharedBuffer(int capacity) {
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    public void put(E e) throws InterruptedException {
        queue.put(e);
    }

    public E take() throws InterruptedException {
        return queue.take();
    }
}

// 2. THE PRODUCER (Separate Class/Thread)
class Producer implements Runnable {
    private final SharedBuffer<String> buffer;

    public Producer(SharedBuffer<String> buffer) {
        this.buffer = buffer;
    }

    @Override
    public void run() {
        try {
            int count = 0;
            while (true) {
                String item = "Item-" + count++;
                buffer.put(item); // Uses the shared class
                System.out.println("Produced: " + item);
                Thread.sleep(500);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// 3. THE CONSUMER (Separate Class/Thread)
class Consumer implements Runnable {
    private final SharedBuffer<String> buffer;

    public Consumer(SharedBuffer<String> buffer) {
        this.buffer = buffer;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String item = buffer.take(); // Uses the shared class
                System.out.println("Consumed: " + item);
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// 4. MAIN METHOD (Wiring them together)
class Main {
    public static void main(String[] args) {
        // ONE shared buffer passed to multiple threads
        SharedBuffer<String> buffer = new SharedBuffer<>(5);

        Thread producerThread = new Thread(new Producer(buffer));
        Thread consumerThread = new Thread(new Consumer(buffer));

        producerThread.start();
        consumerThread.start();
    }
}