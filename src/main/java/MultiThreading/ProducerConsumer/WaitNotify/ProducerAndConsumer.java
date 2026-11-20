package MultiThreading.ProducerConsumer.WaitNotify;

import java.util.*;

public class ProducerAndConsumer<E> {
    private final Queue<E> queue;
    private final Integer maxSize;

    public ProducerAndConsumer(Integer maxSize) {
        this.queue = new LinkedList<>();
        this.maxSize = maxSize;
    }

    synchronized E take() throws InterruptedException {
        // use of while since multiple threads can be blocked
        while (queue.size() == 0) {
            // thread goes into waiting state
            this.wait();
        }

        E poll = queue.poll();

        // one thread will go into be in runnable state , rest will be in blocked state as waiting to aquire the lock
        this.notifyAll();
        return poll;

    }

    synchronized void put(E e) throws InterruptedException {

        while (queue.size() == maxSize) {
            this.wait();
        }

        queue.add(e);
        this.notifyAll();
    }
}
