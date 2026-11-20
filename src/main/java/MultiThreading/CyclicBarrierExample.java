package MultiThreading;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CyclicBarrierExample {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        CyclicBarrier barrier = new CyclicBarrier(3);

        executor.submit(new PlayerTask(barrier));
        executor.submit(new PlayerTask(barrier));
        executor.submit(new PlayerTask(barrier));
    }
}

class PlayerTask implements Runnable {
    private final CyclicBarrier barrier;

    public PlayerTask(CyclicBarrier barrier) {
        this.barrier = barrier;
    }

    @Override
    public void run() {
        while (true) {
            try {
                // Wait until all 3 player threads arrive at the barrier
                barrier.await();

                // Once all arrive, send special message at the exact same time
                System.out.println(Thread.currentThread().getName() + " sending special message.");
                Thread.sleep(1000);
            } catch (Exception e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}