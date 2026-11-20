package MultiThreading.Leetcode.PrintZeroEvenOdd;

import java.util.function.IntConsumer;

class Solution2 {
    private int n;
    boolean isOddChance= false;
    boolean isEvenChance=false;
    public Solution2(int n) {
        this.n = n;
    }

    // printNumber.accept(x) outputs "x", where x is an integer.
    public void zero(IntConsumer printNumber) throws InterruptedException {
        for (int i = 1; i <= n; i++) {

            synchronized(this){
                while(isOddChance==true||isEvenChance==true){
                    this.wait();
                }
                printNumber.accept(0);
                if(i%2==0){
                    isEvenChance=true;
                    this.notifyAll();

                }else{
                    isOddChance=true;
                    this.notifyAll();

                }
            }
        }
    }

    public void even(IntConsumer printNumber) throws InterruptedException {
        for (int i = 2; i <= n; i += 2) {

            synchronized(this){
                while(isEvenChance==false){
                    this.wait();
                }
                printNumber.accept(i);
                isEvenChance=false;
                this.notifyAll();

            }
        }
    }

    public void odd(IntConsumer printNumber) throws InterruptedException {
        for (int i = 1; i <= n; i += 2) {

            synchronized(this){
                while(isOddChance==false){
                    this.wait();
                }
                printNumber.accept(i);
                isOddChance=false;
                this.notifyAll();
            }
        }
    }
}