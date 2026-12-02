import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PoolExample {
    public static void main(String[] args) throws Exception {
        run("AbortPolicy",         new ThreadPoolExecutor.AbortPolicy());
        run("CallerRunsPolicy",    new ThreadPoolExecutor.CallerRunsPolicy());
        run("DiscardPolicy",       new ThreadPoolExecutor.DiscardPolicy());
        run("DiscardOldestPolicy", new ThreadPoolExecutor.DiscardOldestPolicy());
    }

    static void run(String name, RejectedExecutionHandler handler) throws Exception {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                2, 2, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(2),
                handler);

        AtomicInteger executed  = new AtomicInteger();
        AtomicInteger submitted = new AtomicInteger();
        AtomicInteger rejected  = new AtomicInteger();

        for (int i = 1; i <= 10; i++) {
            try {
                pool.execute(() -> {
                    executed.incrementAndGet();
                    try { Thread.sleep(200); } catch (InterruptedException e) {}
                });
                submitted.incrementAndGet();
            } catch (RejectedExecutionException e) {
                rejected.incrementAndGet();
            }
        }

        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        System.out.printf("%-20s 提交成功 %2d  被拒 %2d  真正执行 %2d   消失 %2d%n",
                name, submitted.get(), rejected.get(),
                executed.get(), 10 - executed.get());
    }
}
