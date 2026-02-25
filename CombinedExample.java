import java.util.concurrent.*;

/**
 * Using ExecutorService + CompletableFuture together.
 * 
 * Why combine them?
 * - ExecutorService: fine-grained control over thread pool configuration
 * - CompletableFuture: expressive async composition
 * 
 * Pattern: Define custom pool, then use CompletableFuture with that pool.
 */
public class CombinedExample {

    private static String callExternalApi(String endpoint) {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "data-" + endpoint;
    }

    private static int computeIntensive(int value) {
        // Simulate CPU work
        long sum = 0;
        for (int i = 0; i < 10_000_000; i++) {
            sum += i;
        }
        return value * 2;
    }

    public static void main(String[] args) throws Exception {
        // Custom pool for I/O-bound work (larger pool)
        ExecutorService ioPool = Executors.newFixedThreadPool(10);

        // Custom pool for CPU-bound work (smaller, matches cores)
        ExecutorService cpuPool = Executors.newFixedThreadPool(4);

        System.out.println("=== Using CompletableFuture with custom pools ===\n");

        long start = System.currentTimeMillis();

        // I/O-bound tasks use ioPool
        CompletableFuture<String> api1 = CompletableFuture.supplyAsync(() -> callExternalApi("users"), ioPool);
        CompletableFuture<String> api2 = CompletableFuture.supplyAsync(() -> callExternalApi("orders"), ioPool);
        CompletableFuture<String> api3 = CompletableFuture.supplyAsync(() -> callExternalApi("products"), ioPool);

        // Combine I/O results
        CompletableFuture<String> combinedIo = CompletableFuture.allOf(api1, api2, api3)
            .thenApply(v -> String.join(", ", api1.join(), api2.join(), api3.join()));

        // CPU-bound task uses cpuPool
        CompletableFuture<Integer> cpuWork = combinedIo.thenApplyAsync(
            data -> computeIntensive(data.length()), 
            cpuPool
        );

        // Final result with timeout and fallback
        String finalResult = cpuWork
            .thenApply(result -> "Processed: " + result)
            .orTimeout(1, TimeUnit.SECONDS)
            .exceptionally(ex -> "Error: " + ex.getMessage())
            .join();

        long elapsed = System.currentTimeMillis() - start;

        System.out.println(finalResult);
        System.out.println("Total time: " + elapsed + "ms");

        // Cleanup
        ioPool.shutdown();
        cpuPool.shutdown();
        ioPool.awaitTermination(2, TimeUnit.SECONDS);
        cpuPool.awaitTermination(2, TimeUnit.SECONDS);

        System.out.println("\nKey benefit of combining:");
        System.out.println("- ExecutorService: separate pools for I/O (10 threads) vs CPU (4 threads)");
        System.out.println("- CompletableFuture: clean composition, timeout, error handling");
        System.out.println("- Result: optimal resource usage + readable code");
    }
}
