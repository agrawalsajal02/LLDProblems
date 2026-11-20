package MultiThreading.Initial;

public class Task implements Runnable {
    int ans;
    public Task(int i) {
        this.ans = i;
    }

    @Override
    public void run() {
        System.out.println("Inside Task"+ans);
    }
}
