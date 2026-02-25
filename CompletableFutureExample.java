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
        
        /*  this one isnt optimal because it blocks the main thread until both a and b are done, 
            defeating the purpose of using CompletableFuture
            also it doesnt handle exceptions or timeouts, so if either service takes too long or fails, 
            the whole thing will fail without a fallback 
        */
        //String ra = a.join();
        //String rb = b.join();
        //String result = ra + "-" + rb;

        String result = a.thenCombine(b, (ra, rb) -> ra + "-" + rb)
            .orTimeout(2, TimeUnit.SECONDS)
            .exceptionally(ex -> "fallback")
            .join();

        long ms = System.currentTimeMillis() - start;
        System.out.println("Result: " + result + " in " + ms + " ms");
    }
}
