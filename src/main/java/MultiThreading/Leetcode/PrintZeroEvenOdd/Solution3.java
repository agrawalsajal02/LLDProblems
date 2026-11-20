package MultiThreading.Leetcode.PrintZeroEvenOdd;


import java.util.concurrent.Semaphore;
import java.util.function.IntConsumer;

class Solution3 {
    private int n;
    Semaphore zeroPermit=new Semaphore(1);
    Semaphore oddPermit=new Semaphore(0);
    Semaphore evenPermit=new Semaphore(0);
    public Solution3(int n) {
        this.n = n;
    }

    // printNumber.accept(x) outputs "x", where x is an integer.
    public void zero(IntConsumer printNumber) throws InterruptedException {
        for (int i = 1; i <= n; i++) {
            zeroPermit.acquire(1);
            printNumber.accept(0);
            if(i%2==0){
                evenPermit.release(1);
            }else{
                oddPermit.release(1);
            }
        }
    }

    public void even(IntConsumer printNumber) throws InterruptedException {
        for (int i = 2; i <= n; i += 2) {
            evenPermit.acquire(1);
            printNumber.accept(i);
            zeroPermit.release(1);


        }
    }

    public void odd(IntConsumer printNumber) throws InterruptedException {
        for (int i = 1; i <= n; i += 2) {
            oddPermit.acquire(1);
            printNumber.accept(i);
            zeroPermit.release(1);

        }
    }
}