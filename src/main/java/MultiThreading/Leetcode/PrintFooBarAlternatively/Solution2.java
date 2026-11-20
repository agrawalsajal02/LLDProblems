package MultiThreading.Leetcode.PrintFooBarAlternatively;

class Solution2 {
    private int n;

    boolean isFirstDone=false;

    public Solution2(int n) {
        this.n = n;
    }

    public void foo(Runnable printFoo) throws InterruptedException {

        for (int i = 0; i < n; i++) {

            synchronized(this){
                while(isFirstDone==true){
                    this.wait();
                }
                printFoo.run();
                isFirstDone=true;
                this.notify();
            }

        }
    }

    public void bar(Runnable printBar) throws InterruptedException {

        for (int i = 0; i < n; i++) {


            synchronized(this){
                while(isFirstDone==false){
                    this.wait();
                }
                printBar.run();
                isFirstDone=false;
                this.notify();
            }
        }
    }
}