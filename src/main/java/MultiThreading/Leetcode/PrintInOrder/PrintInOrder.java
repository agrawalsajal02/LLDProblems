package MultiThreading.Leetcode.PrintInOrder;

// https://leetcode.com/problems/print-in-order/


import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class PrintInOrder {
    ReentrantLock lock= new ReentrantLock();
    private boolean isFirstDone = false;
    private boolean isSecondDone = false;

    // why need condition ? we need second thread to wait until first completes. If not used, second thread completes execurtion without printing anything
    private final Condition firstDoneCondition = lock.newCondition();
    private final Condition secondDoneCondition = lock.newCondition();

    public PrintInOrder() {
    }

    public void first(Runnable printFirst) throws InterruptedException {
        lock.lock();

        try{
            if(isFirstDone==false){
                printFirst.run();
                isFirstDone=true;
                firstDoneCondition.signalAll();
            }

        }finally{
            lock.unlock();
        }
        // printFirst.run() outputs "first". Do not change or remove this line.

    }

    public void second(Runnable printSecond) throws InterruptedException {
        lock.lock();

        try{
            while(isFirstDone== false){
                firstDoneCondition.await();
            }

            printSecond.run();
            isSecondDone=true;
            secondDoneCondition.signalAll();

        }finally{
            lock.unlock();
        }
        // printSecond.run() outputs "second". Do not change or remove this line.
        // printSecond.run();
    }

    public void third(Runnable printThird) throws InterruptedException {
        lock.lock();
        try{
            while(isSecondDone==false){
                secondDoneCondition.await();
            }

            printThird.run();
        }finally{
            lock.unlock();
        }
        // printThird.run() outputs "third". Do not change or remove this line.
        // printThird.run();
    }
}