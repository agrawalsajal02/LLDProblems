package MultiThreading.Initial;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Test {
    static void main() {
        ExecutorService executorService= Executors.newFixedThreadPool(10);

        for(int i=0;i<10;i++){
            executorService.execute(new Task(i));
        }

        executorService.execute(()->{
            System.out.println("New Task");
        });
    }
}
