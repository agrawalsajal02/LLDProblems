package MultiThreading.Leetcode.PrintInOrder;

import java.util.concurrent.Semaphore;

class UsingSemaPhore {
    private boolean isFirstDone = false;
    Semaphore s2=new Semaphore(0);
    Semaphore s3=new Semaphore(0);

    public UsingSemaPhore() {
    }

    public void first(Runnable printFirst) throws InterruptedException {
        printFirst.run();
        s2.release(1);

    }

    public void second(Runnable printSecond) throws InterruptedException {
        s2.acquire(1);
        printSecond.run();

        s3.release(1);
    }

    public void third(Runnable printThird) throws InterruptedException {
        s3.acquire(1);
        printThird.run();
    }
}