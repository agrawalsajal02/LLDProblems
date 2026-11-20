package MultiThreading.ProducerConsumer.Lock;

import java.util.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ProducerAndConsumer<E> {
    private final Queue<E> queue;
    private final Integer maxSize;

    private final ReentrantLock lock = new ReentrantLock(true);
    Condition notFull = lock.newCondition();
    Condition notEmpty = lock.newCondition();

    public ProducerAndConsumer(Integer maxSize) {
        this.queue = new LinkedList<>();
        this.maxSize = maxSize;
    }

    E take() throws InterruptedException {
        lock.lock();
        try {
            // use of while since multiple threads can be blocked
            while (queue.size() == 0) {
                // thread goes into waiting state
                notEmpty.await();
            }

            E poll = queue.poll();

            // one thread will go into be in runnable state , rest will be in blocked state as waiting to aquire the lock
            notFull.signalAll();
            return poll;
        } finally {
            lock.unlock();
        }
    }

    void put(E e) throws InterruptedException {
        lock.lock();
        try {
            while (queue.size() == maxSize) {
                notFull.await();
            }

            queue.add(e);
            notEmpty.signalAll();
        } finally {
            lock.unlock();
        }
    }

}
