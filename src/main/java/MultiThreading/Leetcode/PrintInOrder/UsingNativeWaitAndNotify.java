package MultiThreading.Leetcode.PrintInOrder;


class UsingNativeWaitAndNotify {

    private boolean isFirstDone = false;
    private boolean isSecondDone = false;

    public UsingNativeWaitAndNotify() {
    }

    public synchronized void first(Runnable printFirst) throws InterruptedException {
        printFirst.run();
        isFirstDone=true;
        this.notifyAll();
    }

    public synchronized void second(Runnable printSecond) throws InterruptedException {
        while(isFirstDone==false){
            this.wait();
        }

        printSecond.run();
        isSecondDone=true;
        this.notifyAll();
    }

    public synchronized void third(Runnable printThird) throws InterruptedException {
        while(isSecondDone==false){
            this.wait();
        }
        printThird.run();

    }
}