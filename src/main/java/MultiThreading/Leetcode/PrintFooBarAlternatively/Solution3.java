package MultiThreading.Leetcode.PrintFooBarAlternatively;


import java.util.concurrent.Semaphore;

class Solution3 {
    private int n;

    Semaphore foo = new Semaphore(1);
    Semaphore bar = new Semaphore(0);

    public Solution3(int n) {
        this.n = n;
    }

    public void foo(Runnable printFoo) throws InterruptedException {

        for (int i = 0; i < n; i++) {
            foo.acquire(1);
            printFoo.run();
            bar.release(1);

        }
    }

    public void bar(Runnable printBar) throws InterruptedException {

        for (int i = 0; i < n; i++) {
            bar.acquire(1);

            printBar.run();
            foo.release(1);
        }
    }
}
