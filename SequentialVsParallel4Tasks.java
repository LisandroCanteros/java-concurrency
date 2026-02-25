import java.util.concurrent.*;

/**
 * Shows the dramatic difference between sequential, parallel, and hybrid approaches.
 * 4 tasks, each 200ms. Compare total execution times.
 */
public class SequentialVsParallel4Tasks {

    private static String task(String name, int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return name + "-done";
    }

    // ==================== APPROACH 1: Sequential (worst) ====================
    static class Sequential {
        static long run() {
            long start = System.currentTimeMillis();
            String t1 = task("A", 200);
            String t2 = task("B", 200);
            String t3 = task("C", 200);
            String t4 = task("D", 200);
            return System.currentTimeMillis() - start;
        }
    }

    // ==================== APPROACH 2: Fully Parallel (best) ====================
    static class FullyParallel {
        static long run() {
            ExecutorService pool = Executors.newFixedThreadPool(4);
            long start = System.currentTimeMillis();

            CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> task("A", 200), pool);
            CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> task("B", 200), pool);
            CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> task("C", 200), pool);
            CompletableFuture<String> f4 = CompletableFuture.supplyAsync(() -> task("D", 200), pool);

            CompletableFuture.allOf(f1, f2, f3, f4).join();
            long elapsed = System.currentTimeMillis() - start;

            pool.shutdown();
            return elapsed;
        }
    }

    // ==================== APPROACH 3: Hybrid (A,B parallel; then C,D parallel) ====================
    static class Hybrid {
        static long run() {
            ExecutorService pool = Executors.newFixedThreadPool(2);
            long start = System.currentTimeMillis();

            // Phase 1: A and B in parallel
            CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> task("A", 200), pool);
            CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> task("B", 200), pool);

            // Phase 2: Wait for A,B; then C,D in parallel
            CompletableFuture<String> combined = f1.thenCombine(f2, (a, b) -> a + "|" + b);

            CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> task("C", 200), pool);
            CompletableFuture<String> f4 = CompletableFuture.supplyAsync(() -> task("D", 200), pool);

            combined.thenCombine(f3, (_, c) -> c).thenCombine(f4, (c, d) -> c + "|" + d).join();
            long elapsed = System.currentTimeMillis() - start;

            pool.shutdown();
            return elapsed;
        }
    }

    // ==================== APPROACH 4: Smart (A alone; B,C parallel; D after both) ====================
    static class Smart {
        static long run() {
            ExecutorService pool = Executors.newFixedThreadPool(2);
            long start = System.currentTimeMillis();

            CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> task("A", 200), pool);

            CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> task("B", 200), pool);
            CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> task("C", 200), pool);

            f2.thenCombine(f3, (b, c) -> b + "|" + c)
                .thenCombine(f1, (bc, a) -> a + "|" + bc)
                .thenApplyAsync(_ -> task("D", 200), pool)
                .join();

            long elapsed = System.currentTimeMillis() - start;

            pool.shutdown();
            return elapsed;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 4 Tasks, each 200ms ===\n");

        System.out.println("Approach 1: Sequential (A→B→C→D)");
        long seq = Sequential.run();
        System.out.println("Time: " + seq + "ms (theoretical max: 800ms)\n");

        System.out.println("Approach 2: Fully Parallel (all 4 at once)");
        long par = FullyParallel.run();
        System.out.println("Time: " + par + "ms (theoretical max: 200ms)\n");

        System.out.println("Approach 3: Hybrid Phase 1 (A,B) → Phase 2 (C,D)");
        long hyb = Hybrid.run();
        System.out.println("Time: " + hyb + "ms (theoretical max: 400ms)\n");

        System.out.println("Approach 4: Smart (A solo) → (B,C parallel) → (D after both)");
        long smt = Smart.run();
        System.out.println("Time: " + smt + "ms (theoretical max: 600ms)\n");

        System.out.println("=== Summary ===");
        System.out.println(String.format("Sequential:      %4dms (%1.1fx slower than parallel)", seq, (double) seq / par));
        System.out.println(String.format("Fully Parallel:  %4dms (baseline - 1.0x)", par));
        System.out.println(String.format("Hybrid:          %4dms (%1.1fx faster than sequential)", hyb, (double) seq / hyb));
        System.out.println(String.format("Smart:           %4dms (optimized for dependencies)", smt));
    }
}
