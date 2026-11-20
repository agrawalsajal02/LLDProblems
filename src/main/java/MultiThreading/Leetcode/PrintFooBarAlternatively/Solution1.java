package MultiThreading.Leetcode.PrintFooBarAlternatively;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class Solution1 {
    private int n;

    ReentrantLock rcLock= new ReentrantLock();
    Condition condition=rcLock.newCondition();
    boolean isFirstDone=false;

    public Solution1(int n) {
        this.n = n;
    }

    public void foo(Runnable printFoo) throws InterruptedException {

        for (int i = 0; i < n; i++) {
            rcLock.lock();
            try{
                while(isFirstDone==true){
                    condition.await();
                }
                printFoo.run();
                isFirstDone=true;
                condition.signalAll();
            }finally{
                rcLock.unlock();
            }

        }
    }

    public void bar(Runnable printBar) throws InterruptedException {

        for (int i = 0; i < n; i++) {

            rcLock.lock();
            try{
                while(isFirstDone==false){
                    condition.await();
                }
                printBar.run();
                isFirstDone=false;
                condition.signalAll();
            }finally{
                rcLock.unlock();
            }
        }
    }
}