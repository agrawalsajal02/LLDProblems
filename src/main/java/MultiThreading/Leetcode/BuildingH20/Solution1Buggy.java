package MultiThreading.Leetcode.BuildingH20;


import java.util.concurrent.Semaphore;

// it has the race condition here
class Solution1Buggy {
    Semaphore hydrogen= new Semaphore(2);
    Semaphore oxygen= new Semaphore(0);
    public Solution1Buggy() {

    }

    public void hydrogen(Runnable releaseHydrogen) throws InterruptedException {

        hydrogen.acquire(1);
        releaseHydrogen.run();
        oxygen.release(1);
    }

    public void oxygen(Runnable releaseOxygen) throws InterruptedException {

        oxygen.acquire(2);
        releaseOxygen.run();
        hydrogen.release(2);
    }
}