package MultiThreading.ProducerConsumer.WithQueue;

import java.util.concurrent.*;

public class ProducerConsumer<E> {
    BlockingQueue<E>  queue;
    int size;

    public ProducerConsumer(int size){
        this.queue=new ArrayBlockingQueue<E>(size);
        this.size=size;
    }

    // Imp : take is blocking , poll/remove is non blocking
    E take() throws InterruptedException {
        return queue.take();
    }

    // Imp: put is blocking, add/offer is non blocking
    void put(E e) throws InterruptedException {
      queue.put(e);
    }
}
