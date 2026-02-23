import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class IoBoundExecutorExample {
    private static String fakeHttpCall(String id) {
        try {
            Thread.sleep(300); // Simulate I/O latency.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "resp-" + id;
    }

    public static void main(String[] args) throws Exception {
        List<String> ids = List.of("1", "2", "3", "4", "5", "6");

        long start = System.currentTimeMillis();
        for (String id : ids) {
            fakeHttpCall(id);
        }
        long sequentialMs = System.currentTimeMillis() - start;
        System.out.println("Sequential I/O ms: " + sequentialMs);

        ExecutorService pool = Executors.newFixedThreadPool(3);
        start = System.currentTimeMillis();
        for (String id : ids) {
            pool.submit(() -> fakeHttpCall(id));
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        long concurrentMs = System.currentTimeMillis() - start;
        System.out.println("Concurrent I/O ms: " + concurrentMs);
    }
}
