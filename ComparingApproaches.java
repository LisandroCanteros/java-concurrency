import java.util.concurrent.*;

/**
 * Same problem solved two ways:
 * - ExecutorService with Future (manual)
 * - CompletableFuture (declarative)
 * 
 * Problem: Call 3 services, combine results, handle timeout.
 */
public class ComparingApproaches {

    // Simulated services
    private static String getUserProfile(String id) {
        sleep(200);
        return "profile-" + id;
    }

    private static int getBalance(String id) {
        sleep(250);
        return 1000;
    }

    private static String getRiskLevel(String id) {
        sleep(180);
        return "low";
    }

    private static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ==================== APPROACH 1: ExecutorService + Future (manual) ====================
    public static String approach1_ExecutorService(String userId) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        
        Future<String> profileFuture = pool.submit(() -> getUserProfile(userId));
        Future<Integer> balanceFuture = pool.submit(() -> getBalance(userId));
        Future<String> riskFuture = pool.submit(() -> getRiskLevel(userId));

        pool.shutdown();

        // Manual get with timeout for each
        try {
            String profile = profileFuture.get(300, TimeUnit.MILLISECONDS);
            Integer balance = balanceFuture.get(300, TimeUnit.MILLISECONDS);
            String risk = riskFuture.get(300, TimeUnit.MILLISECONDS);
            
            return String.format("User: %s, Balance: %d, Risk: %s", profile, balance, risk);
        } catch (TimeoutException e) {
            // Manual cleanup
            profileFuture.cancel(true);
            balanceFuture.cancel(true);
            riskFuture.cancel(true);
            return "timeout-fallback";
        } catch (Exception e) {
            return "error-fallback";
        }
    }

    // ==================== APPROACH 2: CompletableFuture (declarative) ====================
    public static String approach2_CompletableFuture(String userId) {
        CompletableFuture<String> profile = CompletableFuture.supplyAsync(() -> getUserProfile(userId));
        CompletableFuture<Integer> balance = CompletableFuture.supplyAsync(() -> getBalance(userId));
        CompletableFuture<String> risk = CompletableFuture.supplyAsync(() -> getRiskLevel(userId));

        return profile
            .thenCombine(balance, (p, b) -> new Object[]{p, b})
            .thenCombine(risk, (arr, r) -> 
                String.format("User: %s, Balance: %d, Risk: %s", arr[0], arr[1], r)
            )
            .orTimeout(300, TimeUnit.MILLISECONDS)
            .exceptionally(ex -> "fallback")
            .join();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Approach 1: ExecutorService + Future ===");
        long start = System.currentTimeMillis();
        String result1 = approach1_ExecutorService("123");
        System.out.println(result1);
        System.out.println("Time: " + (System.currentTimeMillis() - start) + "ms\n");

        System.out.println("=== Approach 2: CompletableFuture ===");
        start = System.currentTimeMillis();
        String result2 = approach2_CompletableFuture("123");
        System.out.println(result2);
        System.out.println("Time: " + (System.currentTimeMillis() - start) + "ms\n");

        System.out.println("Key differences:");
        System.out.println("- ExecutorService: more control over pool, manual timeout/exception handling");
        System.out.println("- CompletableFuture: fluent API, easier composition, built-in timeout/fallback");
    }
}
