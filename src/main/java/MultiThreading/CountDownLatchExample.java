package MultiThreading;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CountDownLatchExample {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        CountDownLatch latch = new CountDownLatch(3);

        executor.submit(new DependentService(latch));
        executor.submit(new DependentService(latch));
        executor.submit(new DependentService(latch));

        // Main thread waits until the count reaches 0
        latch.await();
        System.out.println("All dependent services initialized. Main thread proceeding.");
        executor.shutdown();
    }
}

class DependentService implements Runnable {
    private final CountDownLatch latch;

    public DependentService(CountDownLatch latch) {
        this.latch = latch;
    }

    @Override
    public void run() {
        // Perform initialization work (e.g., database connection)
        System.out.println(Thread.currentThread().getName() + " initialized.");

        // Signal completion (non-blocking)
        latch.countDown();

        // Thread can continue with other work
    }
}