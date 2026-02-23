import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ConcurrencyBasics {
    private static void task(String name, int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Done " + name + " on " + Thread.currentThread().getName());
    }

    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();

        // Sequential: tasks run one after another on the main thread.
        task("A", 400);
        task("B", 400);
        task("C", 400);

        long sequentialMs = System.currentTimeMillis() - start;
        System.out.println("Sequential total ms: " + sequentialMs);

        // Concurrent: tasks submitted to a pool; can overlap waiting time.
        ExecutorService pool = Executors.newFixedThreadPool(3);
        start = System.currentTimeMillis();

        pool.submit(() -> task("A", 400));
        pool.submit(() -> task("B", 400));
        pool.submit(() -> task("C", 400));

        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        long concurrentMs = System.currentTimeMillis() - start;
        System.out.println("Concurrent total ms: " + concurrentMs);
    }
}
