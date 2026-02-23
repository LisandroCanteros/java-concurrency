import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class CompletableFutureExample {
    private static String serviceA() {
        sleep(300);
        return "A";
    }

    private static String serviceB() {
        sleep(300);
        return "B";
    }

    private static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        CompletableFuture<String> a = CompletableFuture.supplyAsync(CompletableFutureExample::serviceA);
        CompletableFuture<String> b = CompletableFuture.supplyAsync(CompletableFutureExample::serviceB);

        String result = a.thenCombine(b, (ra, rb) -> ra + "-" + rb)
            .orTimeout(2, TimeUnit.SECONDS)
            .exceptionally(ex -> "fallback")
            .join();

        long ms = System.currentTimeMillis() - start;
        System.out.println("Result: " + result + " in " + ms + " ms");
    }
}
