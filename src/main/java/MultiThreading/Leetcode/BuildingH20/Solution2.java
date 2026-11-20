package MultiThreading.Leetcode.BuildingH20;


import java.util.concurrent.Semaphore;

class Solution2 {
    Semaphore hydrogen= new Semaphore(2);
    Semaphore oxygen= new Semaphore(0);
    public Solution2() {

    }

    public void hydrogen(Runnable releaseHydrogen) throws InterruptedException {

        hydrogen.acquire(1);
        releaseHydrogen.run();
        oxygen.release(1); // Each H gives 1 permit to Oxygen
    }

    public void oxygen(Runnable releaseOxygen) throws InterruptedException {

        oxygen.acquire(2); // Oxygen waits for 2 H permits
        releaseOxygen.run();
        hydrogen.release(2); // Oxygen refills 2 H permits for the next batch
    }
}
