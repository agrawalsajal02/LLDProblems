package MultiThreading.Leetcode.PrintZeroEvenOdd;


import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.IntConsumer;

class Solution1 {
    private int n;
    ReentrantLock lock= new ReentrantLock();
    Condition cZero=lock.newCondition();
    Condition cEven=lock.newCondition();
    Condition cOdd=lock.newCondition();

    boolean isOddChance= false;
    boolean isEvenChance=false;
    public Solution1(int n) {
        this.n = n;
    }

    // printNumber.accept(x) outputs "x", where x is an integer.
    public void zero(IntConsumer printNumber) throws InterruptedException {
        for (int i = 1; i <= n; i++) {
            lock.lock();
            try{
                while(isOddChance==true||isEvenChance==true){
                    cZero.await();
                }
                printNumber.accept(0);
                if(i%2==0){
                    isEvenChance=true;
                    cEven.signal();

                }else{
                    isOddChance=true;
                    cOdd.signal();

                }
            }finally{
                lock.unlock();
            }
        }
    }

    public void even(IntConsumer printNumber) throws InterruptedException {
        for (int i = 2; i <= n; i += 2) {
            lock.lock();
            try{
                while(isEvenChance==false){
                    cEven.await();
                }
                printNumber.accept(i);
                isEvenChance=false;
                cZero.signal();

            }finally{
                lock.unlock();
            }
        }
    }

    public void odd(IntConsumer printNumber) throws InterruptedException {
        for (int i = 1; i <= n; i += 2) {
            lock.lock();
            try{
                while(isOddChance==false){
                    cOdd.await();
                }
                printNumber.accept(i);
                isOddChance=false;
                cZero.signal();
            }finally{
                lock.unlock();
            }
        }
    }
}